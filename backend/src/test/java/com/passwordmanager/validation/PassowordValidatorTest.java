package com.passwordmanager.validation;

import com.passwordmanager.domain.exception.VaultException;
import com.passwordmanager.infrastructure.validation.PasswordValidator;
import com.passwordmanager.infrastructure.validation.PasswordValidator.PasswordStrength;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class PasswordValidatorTest {

    private PasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PasswordValidator();
    }

    @Test
    @DisplayName("Título válido não deve lançar exceção")
    void validTitleShouldNotThrow() {
        assertThatNoException().isThrownBy(() -> validator.validateTitle("Google"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    @DisplayName("Título vazio ou em branco deve lançar exceção")
    void emptyTitleShouldThrow(String title) {
        assertThatThrownBy(() -> validator.validateTitle(title))
                .isInstanceOf(VaultException.class);
    }

    @Test
    @DisplayName("Senha com menos de 8 caracteres deve lançar exceção")
    void shortPasswordShouldThrow() {
        assertThatThrownBy(() -> validator.validatePassword("1234567"))
                .isInstanceOf(VaultException.class)
                .hasMessageContaining("8");
    }

    @Test
    @DisplayName("Senha fraca deve ser avaliada como WEAK")
    void weakPasswordEvaluation() {
        assertThat(validator.evaluateStrength("12345678")).isEqualTo(PasswordStrength.WEAK);
    }

    @Test
    @DisplayName("Senha com letras, números e símbolos longa deve ser VERY_STRONG")
    void strongPasswordEvaluation() {
        assertThat(validator.evaluateStrength("MyStr0ng!Pass#2024"))
                .isEqualTo(PasswordStrength.VERY_STRONG);
    }

    @Test
    @DisplayName("Senha mestra curta deve lançar exceção")
    void shortMasterPasswordShouldThrow() {
        assertThatThrownBy(() -> validator.validateMasterPassword("curta".toCharArray()))
                .isInstanceOf(VaultException.class)
                .hasMessageContaining("12");
    }
}