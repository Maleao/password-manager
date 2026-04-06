package com.passwordmanager.application.usecase;

import com.passwordmanager.application.port.VaultRepository;
import com.passwordmanager.domain.entity.PasswordEntry;

import java.util.List;

public class SearchPasswordUseCase {

    private final VaultRepository repository;

    public SearchPasswordUseCase(VaultRepository repository) {
        this.repository = repository;
    }

    public List<PasswordEntry> execute(String query) {
        String lowerQuery = query.toLowerCase();
        return repository.load().stream()
                .filter(e -> e.getTitle().toLowerCase().contains(lowerQuery)
                        || e.getUsername().toLowerCase().contains(lowerQuery)
                        || (e.getUrl() != null && e.getUrl().toLowerCase().contains(lowerQuery)))
                .toList();
    }
}