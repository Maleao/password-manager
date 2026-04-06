package com.passwordmanager.infrastructure.crypto;

import com.passwordmanager.domain.exception.VaultException;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

/**
 * Criptografia AES-256-GCM.
 * GCM é um modo autenticado: além de criptografar, gera uma tag
 * que detecta qualquer adulteração no arquivo (integridade garantida).
 */
public class CryptoService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;   // 96 bits — recomendado para GCM
    private static final int TAG_LENGTH = 128;  // bits

    /**
     * Retorna: [IV (12 bytes)] + [dados criptografados + tag GCM]
     */
    public byte[] encrypt(byte[] data, SecretKeySpec key) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            var cipher = Cipher.getInstance(ALGORITHM);
            var paramSpec = new GCMParameterSpec(TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, paramSpec);

            byte[] encrypted = cipher.doFinal(data);

            // Concatena IV + dados criptografados
            byte[] result = new byte[IV_LENGTH + encrypted.length];
            System.arraycopy(iv, 0, result, 0, IV_LENGTH);
            System.arraycopy(encrypted, 0, result, IV_LENGTH, encrypted.length);

            return result;
        } catch (Exception e) {
            throw new VaultException("Erro ao criptografar dados", e);
        }
    }

    /**
     * Espera: [IV (12 bytes)] + [dados criptografados + tag GCM]
     */
    public byte[] decrypt(byte[] encryptedData, SecretKeySpec key) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            System.arraycopy(encryptedData, 0, iv, 0, IV_LENGTH);

            byte[] cipherText = new byte[encryptedData.length - IV_LENGTH];
            System.arraycopy(encryptedData, IV_LENGTH, cipherText, 0, cipherText.length);

            var cipher = Cipher.getInstance(ALGORITHM);
            var paramSpec = new GCMParameterSpec(TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, paramSpec);

            return cipher.doFinal(cipherText);
        } catch (Exception e) {
            throw new VaultException("Falha ao descriptografar. Senha incorreta ou arquivo corrompido.", e);
        }
    }
}