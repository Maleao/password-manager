package com.passwordmanager.config;

import com.passwordmanager.application.usecase.*;
import com.passwordmanager.infrastructure.crypto.CryptoService;
import com.passwordmanager.infrastructure.crypto.MasterKeyService;
import com.passwordmanager.infrastructure.persistence.FileVaultRepository;
import com.passwordmanager.infrastructure.validation.PasswordValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

@Configuration
public class VaultConfig {

    @Value("${vault.path}")
    private String vaultPath;

    @Bean
    public CryptoService cryptoService() {
        return new CryptoService();
    }

    @Bean
    public MasterKeyService masterKeyService() {
        return new MasterKeyService();
    }

    @Bean
    public FileVaultRepository fileVaultRepository(CryptoService cryptoService,
                                                   MasterKeyService masterKeyService) {
        return new FileVaultRepository(Path.of(vaultPath), cryptoService, masterKeyService);
    }

    @Bean
    public PasswordValidator passwordValidator() {
        return new PasswordValidator();
    }

    @Bean
    public AddPasswordUseCase addPasswordUseCase(FileVaultRepository repository,
                                                 PasswordValidator validator) {
        return new AddPasswordUseCase(repository, validator);
    }

    @Bean
    public ListPasswordsUseCase listPasswordsUseCase(FileVaultRepository repository) {
        return new ListPasswordsUseCase(repository);
    }

    @Bean
    public DeletePasswordUseCase deletePasswordUseCase(FileVaultRepository repository) {
        return new DeletePasswordUseCase(repository);
    }

    @Bean
    public SearchPasswordUseCase searchPasswordUseCase(FileVaultRepository repository) {
        return new SearchPasswordUseCase(repository);
    }
}