package com.passwordmanager.infrastructure.crypto;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;

/**
 * Deriva uma chave AES-256 a partir da senha mestra usando PBKDF2.
 * O salt garante que duas senhas iguais gerem chaves diferentes,
 * protegendo contra ataques de dicionário e rainbow tables.
 */
public class MasterKeyService {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 310_000; // Recomendação OWASP 2023
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 32;

    public byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    public SecretKeySpec deriveKey(char[] masterPassword, byte[] salt) {
        try {
            var spec = new PBEKeySpec(masterPassword, salt, ITERATIONS, KEY_LENGTH);
            var factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            spec.clearPassword(); // limpa da memória imediatamente
            return new SecretKeySpec(keyBytes, "AES");
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Erro ao derivar chave mestra", e);
        }
    }

    /**
     * Gera um hash da senha mestra para verificação no login.
     * Usamos PBKDF2 novamente com um salt diferente (o hash salt).
     */
    public byte[] hashMasterPassword(char[] masterPassword, byte[] salt) {
        try {
            var spec = new PBEKeySpec(masterPassword, salt, ITERATIONS, KEY_LENGTH);
            var factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return hash;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Erro ao fazer hash da senha mestra", e);
        }
    }

    public boolean verifyMasterPassword(char[] masterPassword, byte[] storedHash, byte[] salt) {
        byte[] hash = hashMasterPassword(masterPassword, salt);
        boolean match = Arrays.equals(hash, storedHash);
        Arrays.fill(hash, (byte) 0); // limpa da memória
        return match;
    }
}