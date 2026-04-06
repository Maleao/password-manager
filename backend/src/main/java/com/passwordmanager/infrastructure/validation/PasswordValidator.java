package com.passwordmanager.infrastructure.validation;

import com.passwordmanager.domain.exception.VaultException;

public class PasswordValidator {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MIN_MASTER_PASSWORD_LENGTH = 12;

    public void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new VaultException("O título não pode ser vazio.");
        }
        if (title.length() > 100) {
            throw new VaultException("O título não pode ter mais de 100 caracteres.");
        }
    }

    public void validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new VaultException("A senha não pode ser vazia.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new VaultException("A senha deve ter pelo menos %d caracteres.".formatted(MIN_PASSWORD_LENGTH));
        }
    }

    public void validateMasterPassword(char[] password) {
        if (password == null || password.length < MIN_MASTER_PASSWORD_LENGTH) {
            throw new VaultException(
                    "A senha mestra deve ter pelo menos %d caracteres.".formatted(MIN_MASTER_PASSWORD_LENGTH));
        }
    }

    public PasswordStrength evaluateStrength(String password) {
        if (password == null || password.length() < 8) return PasswordStrength.WEAK;

        int score = 0;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[^A-Za-z0-9].*")) score++;

        return switch (score) {
            case 0, 1, 2 -> PasswordStrength.WEAK;
            case 3, 4 -> PasswordStrength.MEDIUM;
            case 5 -> PasswordStrength.STRONG;
            default -> PasswordStrength.VERY_STRONG;
        };
    }

    public enum PasswordStrength {
        WEAK("Fraca"), MEDIUM("Média"), STRONG("Forte"), VERY_STRONG("Muito Forte");

        private final String label;
        PasswordStrength(String label) { this.label = label; }
        public String getLabel() { return label; }
    }
}