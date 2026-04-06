package com.passwordmanager.application.usecase;

import com.passwordmanager.application.port.VaultRepository;
import com.passwordmanager.domain.entity.PasswordEntry;
import com.passwordmanager.infrastructure.validation.PasswordValidator;


public class AddPasswordUseCase {

    private final VaultRepository repository;
    private final PasswordValidator validator;

    public AddPasswordUseCase(VaultRepository repository, PasswordValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    public PasswordEntry execute(String title, String username, String password, String url, String notes) {
        validator.validateTitle(title);
        validator.validatePassword(password);

        var entries = repository.load();
        var entry = new PasswordEntry(title, username, password, url, notes);
        entries.add(entry);
        repository.save(entries);

        return entry;
    }
}