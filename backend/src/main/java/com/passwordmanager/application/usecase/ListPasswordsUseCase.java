package com.passwordmanager.application.usecase;

import com.passwordmanager.application.port.VaultRepository;
import com.passwordmanager.domain.entity.PasswordEntry;

import java.util.Collections;
import java.util.List;

public class ListPasswordsUseCase {

        private final VaultRepository repository;

        public ListPasswordsUseCase(VaultRepository repository) {
            this.repository = repository;
        }

        public List<PasswordEntry> execute() {
            return Collections.unmodifiableList(repository.load());
        }
}
