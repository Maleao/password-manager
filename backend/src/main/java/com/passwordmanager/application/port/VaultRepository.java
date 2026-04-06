package com.passwordmanager.application.port;

import com.passwordmanager.domain.entity.PasswordEntry;

import java.util.List;
import java.util.Optional;

public interface VaultRepository {
    void save(List<PasswordEntry> entries);
    List<PasswordEntry> load();
    boolean vaultExists();
}