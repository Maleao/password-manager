package com.passwordmanager.crypto;

import com.passwordmanager.domain.exception.VaultException;
import com.passwordmanager.infrastructure.crypto.CryptoService;
import com.passwordmanager.infrastructure.crypto.MasterKeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.spec.SecretKeySpec;

import static org.assertj.core.api.Assertions.*;

class CryptoServiceTest {

    private CryptoService cryptoService;
    private MasterKeyService masterKeyService;
    private SecretKeySpec key;

    @BeforeEach
    void setUp() {
        cryptoService = new CryptoService();
        masterKeyService = new MasterKeyService();
        byte[] salt = masterKeyService.generateSalt();
        key = masterKeyService.deriveKey("senha-teste-123".toCharArray(), salt);
    }

    @Test
    @DisplayName("Deve criptografar e descriptografar corretamente")
    void shouldEncryptAndDecrypt() {
        byte[] original = "dados sensíveis aqui".getBytes();
        byte[] encrypted = cryptoService.encrypt(original, key);
        byte[] decrypted = cryptoService.decrypt(encrypted, key);

        assertThat(decrypted).isEqualTo(original);
    }

    @Test
    @DisplayName("Dados criptografados não devem conter o texto original")
    void encryptedShouldNotContainPlainText() {
        byte[] original = "senha-super-secreta".getBytes();
        byte[] encrypted = cryptoService.encrypt(original, key);

        assertThat(encrypted).isNotEqualTo(original);
    }

    @Test
    @DisplayName("Duas criptografias do mesmo dado devem ser diferentes (IV aleatório)")
    void sameDataShouldProduceDifferentCipherText() {
        byte[] data = "mesmo dado".getBytes();
        byte[] enc1 = cryptoService.encrypt(data, key);
        byte[] enc2 = cryptoService.encrypt(data, key);

        assertThat(enc1).isNotEqualTo(enc2);
    }

    @Test
    @DisplayName("Descriptografar com chave errada deve lançar VaultException")
    void wrongKeyShouldThrowException() {
        byte[] data = "dado secreto".getBytes();
        byte[] encrypted = cryptoService.encrypt(data, key);

        byte[] wrongSalt = masterKeyService.generateSalt();
        SecretKeySpec wrongKey = masterKeyService.deriveKey("outra-senha".toCharArray(), wrongSalt);

        assertThatThrownBy(() -> cryptoService.decrypt(encrypted, wrongKey))
                .isInstanceOf(VaultException.class)
                .hasMessageContaining("Falha ao descriptografar");
    }

    @Test
    @DisplayName("Dados adulterados devem ser detectados pelo GCM")
    void tamperedDataShouldBeDetected() {
        byte[] data = "dado integro".getBytes();
        byte[] encrypted = cryptoService.encrypt(data, key);

        // Adultera um byte no meio dos dados
        encrypted[encrypted.length / 2] ^= 0xFF;

        assertThatThrownBy(() -> cryptoService.decrypt(encrypted, key))
                .isInstanceOf(VaultException.class);
    }
}