package com.passwordmanager.infrastructure.persistence;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.passwordmanager.application.port.VaultRepository;
import com.passwordmanager.domain.entity.PasswordEntry;
import com.passwordmanager.domain.exception.AuthenticationException;
import com.passwordmanager.domain.exception.VaultException;
import com.passwordmanager.infrastructure.crypto.CryptoService;
import com.passwordmanager.infrastructure.crypto.MasterKeyService;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileVaultRepository implements VaultRepository {

    private final Path vaultPath;
    private final CryptoService cryptoService;
    private final MasterKeyService masterKeyService;
    private final Gson gson;

    private VaultData cachedVault;
    private SecretKeySpec cachedKey;

    public FileVaultRepository(Path vaultPath, CryptoService cryptoService, MasterKeyService masterKeyService) {
        this.vaultPath = vaultPath;
        this.cryptoService = cryptoService;
        this.masterKeyService = masterKeyService;
        this.gson = buildGson();
    }

    /**
     * Cria um novo vault com a senha mestra fornecida.
     */
    public void initializeVault(char[] masterPassword) {
        byte[] keySalt = masterKeyService.generateSalt();
        byte[] hashSalt = masterKeyService.generateSalt();

        var vault = new VaultData();
        vault.setKeySalt(keySalt);
        vault.setHashSalt(hashSalt);
        vault.setMasterPasswordHash(masterKeyService.hashMasterPassword(masterPassword, hashSalt));
        vault.setEntries(new ArrayList<>());

        SecretKeySpec key = masterKeyService.deriveKey(masterPassword, keySalt);

        this.cachedVault = vault;
        this.cachedKey = key;

        persistToFile(vault, key);
    }

    /**
     * Abre um vault existente verificando a senha mestra.
     */
    public void unlockVault(char[] masterPassword) {
        if (!vaultExists()) {
            throw new VaultException("Arquivo vault não encontrado: " + vaultPath);
        }

        VaultData vault = loadFromFile(masterPassword);

        if (!masterKeyService.verifyMasterPassword(masterPassword, vault.getMasterPasswordHash(), vault.getHashSalt())) {
            throw new AuthenticationException("Senha mestra incorreta.");
        }

        SecretKeySpec key = masterKeyService.deriveKey(masterPassword, vault.getKeySalt());
        this.cachedVault = vault;
        this.cachedKey = key;
    }

    @Override
    public List<PasswordEntry> load() {
        ensureUnlocked();
        return new ArrayList<>(cachedVault.getEntries());
    }

    @Override
    public boolean vaultExists() {
        return Files.exists(vaultPath);
    }

    public void lock() {
        this.cachedVault = null;
        if (this.cachedKey != null) {
            // Zera os bytes da chave da memória
            Arrays.fill(this.cachedKey.getEncoded(), (byte) 0);
            this.cachedKey = null;
        }
    }

    private void persistToFile(VaultData vault, SecretKeySpec key) {
        try {
            String json = gson.toJson(vault);
            byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);
            byte[] encrypted = cryptoService.encrypt(jsonBytes, key);
            Files.write(vaultPath, encrypted);
        } catch (IOException e) {
            throw new VaultException("Erro ao salvar vault", e);
        }
    }

    private VaultData loadFromFile(char[] masterPassword) {
        try {
            byte[] encrypted = Files.readAllBytes(vaultPath);

            // Para descriptografar precisamos do salt, mas ele está dentro do vault criptografado.
            // Solução: guardamos os salts não criptografados no início do arquivo.
            // Por simplicidade nesta fase, vamos usar uma abordagem diferente:
            // O arquivo começa com os salts em plain text (não é segredo), seguido dos dados criptografados.
            // Salts não precisam ser secretos, apenas únicos.
            return loadVaultWithSaltsHeader(encrypted, masterPassword);
        } catch (IOException e) {
            throw new VaultException("Erro ao ler vault", e);
        }
    }

    /**
     * Formato do arquivo:
     * [4 bytes: tamanho do header JSON][header JSON com salts][dados AES-GCM criptografados]
     *
     * O header contém apenas os salts (não são segredos).
     * Os dados criptografados contém tudo incluindo o hash da senha mestra.
     */
    private VaultData loadVaultWithSaltsHeader(byte[] fileBytes, char[] masterPassword) {
        // Lê o tamanho do header
        int headerSize = ((fileBytes[0] & 0xFF) << 24) | ((fileBytes[1] & 0xFF) << 16)
                | ((fileBytes[2] & 0xFF) << 8) | (fileBytes[3] & 0xFF);

        byte[] headerBytes = new byte[headerSize];
        System.arraycopy(fileBytes, 4, headerBytes, 0, headerSize);

        JsonObject header = JsonParser.parseString(new String(headerBytes, StandardCharsets.UTF_8)).getAsJsonObject();
        byte[] keySalt = gson.fromJson(header.get("keySalt"), byte[].class);
        byte[] hashSalt = gson.fromJson(header.get("hashSalt"), byte[].class);

        // Deriva a chave com o keySalt
        SecretKeySpec key = masterKeyService.deriveKey(masterPassword, keySalt);

        // Descriptografa os dados
        int encryptedOffset = 4 + headerSize;
        byte[] encryptedData = new byte[fileBytes.length - encryptedOffset];
        System.arraycopy(fileBytes, encryptedOffset, encryptedData, 0, encryptedData.length);

        byte[] decrypted = cryptoService.decrypt(encryptedData, key);
        VaultData vault = gson.fromJson(new String(decrypted, StandardCharsets.UTF_8), VaultData.class);

        // Garante que os salts estão corretos no objeto
        vault.setKeySalt(keySalt);
        vault.setHashSalt(hashSalt);

        return vault;
    }

    private void persistToFile(VaultData vault, SecretKeySpec key, boolean withHeader) {
        try {
            // Monta o header com os salts
            JsonObject header = new JsonObject();
            header.add("keySalt", gson.toJsonTree(vault.getKeySalt()));
            header.add("hashSalt", gson.toJsonTree(vault.getHashSalt()));
            byte[] headerBytes = header.toString().getBytes(StandardCharsets.UTF_8);

            // Criptografa os dados completos
            String json = gson.toJson(vault);
            byte[] encrypted = cryptoService.encrypt(json.getBytes(StandardCharsets.UTF_8), key);

            // Monta o arquivo: [4 bytes tamanho header][header][dados criptografados]
            byte[] result = new byte[4 + headerBytes.length + encrypted.length];
            result[0] = (byte) (headerBytes.length >> 24);
            result[1] = (byte) (headerBytes.length >> 16);
            result[2] = (byte) (headerBytes.length >> 8);
            result[3] = (byte) (headerBytes.length);
            System.arraycopy(headerBytes, 0, result, 4, headerBytes.length);
            System.arraycopy(encrypted, 0, result, 4 + headerBytes.length, encrypted.length);

            Files.write(vaultPath, result);
        } catch (IOException e) {
            throw new VaultException("Erro ao salvar vault", e);
        }
    }

    @Override
    public void save(List<PasswordEntry> entries) {
        ensureUnlocked();
        cachedVault.setEntries(entries);
        persistToFile(cachedVault, cachedKey, true);
    }

    private void ensureUnlocked() {
        if (cachedVault == null || cachedKey == null) {
            throw new VaultException("Vault não está desbloqueado. Faça login primeiro.");
        }
    }

    private Gson buildGson() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>) (src, type, ctx) ->
                                new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>) (json, type, ctx) ->
                                LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .create();
    }
}