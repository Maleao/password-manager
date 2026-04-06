package com.passwordmanager.application.usecase;

import com.passwordmanager.application.port.VaultRepository;
import com.passwordmanager.domain.exception.VaultException;

public class DeletePasswordUseCase {

    private final VaultRepository repository;

    public DeletePasswordUseCase(VaultRepository repository) {
        this.repository = repository;
    }

    public void execute(String id) {
        var entries = repository.load();
        boolean removed = entries.removeIf(e -> e.getId().equals(id));

        if (!removed) {
            throw new VaultException("Entrada não encontrada com id: " + id);
        }

        repository.save(entries);
    }
}