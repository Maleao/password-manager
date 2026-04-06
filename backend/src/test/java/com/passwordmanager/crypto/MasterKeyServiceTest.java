package com.passwordmanager.crypto;

import com.passwordmanager.infrastructure.crypto.MasterKeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class MasterKeyServiceTest {

    private MasterKeyService masterKeyService;

    @BeforeEach
    void setUp() {
        masterKeyService = new MasterKeyService();
    }

    @Test
    @DisplayName("Salts gerados devem ser únicos")
    void saltsShouldBeUnique() {
        byte[] salt1 = masterKeyService.generateSalt();
        byte[] salt2 = masterKeyService.generateSalt();
        assertThat(salt1).isNotEqualTo(salt2);
    }

    @Test
    @DisplayName("Salt deve ter 32 bytes")
    void saltShouldHaveCorrectLength() {
        byte[] salt = masterKeyService.generateSalt();
        assertThat(salt).hasSize(32);
    }

    @Test
    @DisplayName("Mesma senha e salt devem gerar a mesma chave (determinístico)")
    void samePasswordAndSaltShouldProduceSameKey() {
        char[] password = "minha-senha-mestra".toCharArray();
        byte[] salt = masterKeyService.generateSalt();

        var key1 = masterKeyService.deriveKey(password, salt);
        var key2 = masterKeyService.deriveKey(password, salt);

        assertThat(key1.getEncoded()).isEqualTo(key2.getEncoded());
    }

    @Test
    @DisplayName("Senhas diferentes devem gerar chaves diferentes")
    void differentPasswordsShouldProduceDifferentKeys() {
        byte[] salt = masterKeyService.generateSalt();
        var key1 = masterKeyService.deriveKey("senha-a".toCharArray(), salt);
        var key2 = masterKeyService.deriveKey("senha-b".toCharArray(), salt);

        assertThat(key1.getEncoded()).isNotEqualTo(key2.getEncoded());
    }

    @Test
    @DisplayName("Verificação de senha mestra deve retornar true para senha correta")
    void verifyCorrectMasterPassword() {
        char[] password = "senha-mestra-correta".toCharArray();
        byte[] salt = masterKeyService.generateSalt();
        byte[] hash = masterKeyService.hashMasterPassword(password, salt);

        assertThat(masterKeyService.verifyMasterPassword(password, hash, salt)).isTrue();
    }

    @Test
    @DisplayName("Verificação de senha mestra deve retornar false para senha errada")
    void verifyWrongMasterPassword() {
        byte[] salt = masterKeyService.generateSalt();
        byte[] hash = masterKeyService.hashMasterPassword("senha-correta".toCharArray(), salt);

        assertThat(masterKeyService.verifyMasterPassword("senha-errada".toCharArray(), hash, salt)).isFalse();
    }
}