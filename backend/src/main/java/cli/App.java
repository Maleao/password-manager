package cli;

import com.passwordmanager.application.usecase.*;
import com.passwordmanager.infrastructure.crypto.CryptoService;
import com.passwordmanager.infrastructure.crypto.MasterKeyService;
import com.passwordmanager.infrastructure.persistence.FileVaultRepository;
import com.passwordmanager.infrastructure.validation.PasswordValidator;

import java.nio.file.Path;

public class App {

    public static void main(String[] args) {
        // Define onde o vault vai ficar salvo
        // Em produção (pendrive), isso virá de um argumento ou config
        Path vaultPath = Path.of("vault.enc");

        var cryptoService = new CryptoService();
        var masterKeyService = new MasterKeyService();
        var repository = new FileVaultRepository(vaultPath, cryptoService, masterKeyService);
        var validator = new PasswordValidator();

        var addUseCase = new AddPasswordUseCase(repository, validator);
        var listUseCase = new ListPasswordsUseCase(repository);
        var deleteUseCase = new DeletePasswordUseCase(repository);
        var searchUseCase = new SearchPasswordUseCase(repository);

        var cli = new CLI(repository, validator, addUseCase, listUseCase, deleteUseCase, searchUseCase);
        cli.start();
    }
}