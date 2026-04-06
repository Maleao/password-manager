package cli;

import com.passwordmanager.application.usecase.*;
import com.passwordmanager.domain.entity.PasswordEntry;
import com.passwordmanager.domain.exception.AuthenticationException;
import com.passwordmanager.domain.exception.VaultException;
import com.passwordmanager.infrastructure.persistence.FileVaultRepository;
import com.passwordmanager.infrastructure.validation.PasswordValidator;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class CLI {

    private static final String RESET  = "\033[0m";
    private static final String BOLD   = "\033[1m";
    private static final String GREEN  = "\033[0;32m";
    private static final String YELLOW = "\033[0;33m";
    private static final String RED    = "\033[0;31m";
    private static final String CYAN   = "\033[0;36m";
    private static final String DIM    = "\033[2m";

    private final FileVaultRepository repository;
    private final PasswordValidator validator;
    private final AddPasswordUseCase addUseCase;
    private final ListPasswordsUseCase listUseCase;
    private final DeletePasswordUseCase deleteUseCase;
    private final SearchPasswordUseCase searchUseCase;
    private final Scanner scanner;

    public CLI(FileVaultRepository repository, PasswordValidator validator,
               AddPasswordUseCase addUseCase, ListPasswordsUseCase listUseCase,
               DeletePasswordUseCase deleteUseCase, SearchPasswordUseCase searchUseCase) {
        this.repository = repository;
        this.validator = validator;
        this.addUseCase = addUseCase;
        this.listUseCase = listUseCase;
        this.deleteUseCase = deleteUseCase;
        this.searchUseCase = searchUseCase;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printBanner();

        if (!repository.vaultExists()) {
            handleFirstAccess();
        } else {
            handleLogin();
        }

        mainMenu();
        repository.lock();
        println(GREEN + "\n🔒 Vault bloqueado. Até logo!" + RESET);
    }

    private void handleFirstAccess() {
        println(YELLOW + "Nenhum vault encontrado. Vamos criar o seu." + RESET);
        println(DIM + "A senha mestra precisa ter no mínimo 12 caracteres." + RESET);

        char[] password = null;
        char[] confirm = null;

        try {
            while (true) {
                password = readPassword("Digite sua senha mestra: ");
                try {
                    validator.validateMasterPassword(password);
                } catch (VaultException e) {
                    println(RED + "✗ " + e.getMessage() + RESET);
                    Arrays.fill(password, '\0');
                    continue;
                }

                confirm = readPassword("Confirme sua senha mestra: ");

                if (!Arrays.equals(password, confirm)) {
                    println(RED + "✗ As senhas não coincidem. Tente novamente." + RESET);
                    Arrays.fill(password, '\0');
                    Arrays.fill(confirm, '\0');
                    continue;
                }

                break;
            }

            repository.initializeVault(password);
            println(GREEN + "✓ Vault criado com sucesso!" + RESET);
        } finally {
            if (password != null) Arrays.fill(password, '\0');
            if (confirm != null) Arrays.fill(confirm, '\0');
        }
    }

    private void handleLogin() {
        int attempts = 0;
        int maxAttempts = 3;

        while (attempts < maxAttempts) {
            char[] password = readPassword("Senha mestra: ");
            try {
                repository.unlockVault(password);
                Arrays.fill(password, '\0');
                println(GREEN + "✓ Vault desbloqueado." + RESET);
                return;
            } catch (AuthenticationException e) {
                Arrays.fill(password, '\0');
                attempts++;
                int remaining = maxAttempts - attempts;
                if (remaining > 0) {
                    println(RED + "✗ Senha incorreta. " + remaining + " tentativa(s) restante(s)." + RESET);
                } else {
                    println(RED + "✗ Muitas tentativas incorretas. Encerrando." + RESET);
                    System.exit(1);
                }
            }
        }
    }

    private void mainMenu() {
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleList();
                case "2" -> handleAdd();
                case "3" -> handleSearch();
                case "4" -> handleDelete();
                case "5" -> handleGeneratePassword();
                case "0" -> { return; }
                default -> println(YELLOW + "Opção inválida." + RESET);
            }
        }
    }

    private void handleList() {
        List<PasswordEntry> entries = listUseCase.execute();
        if (entries.isEmpty()) {
            println(DIM + "\nNenhuma senha cadastrada ainda." + RESET);
            return;
        }
        println(CYAN + BOLD + "\n═══ Suas senhas (" + entries.size() + ") ═══" + RESET);
        entries.forEach(this::printEntry);
    }

    private void handleAdd() {
        println(CYAN + BOLD + "\n═══ Nova entrada ═══" + RESET);

        String title = readInput("Título *: ");
        String username = readInput("Usuário/Email: ");

        String password;
        println("Deixe em branco para gerar uma senha segura automaticamente.");
        String passwordInput = readInput("Senha: ");

        if (passwordInput.isBlank()) {
            password = generateSecurePassword(20);
            println(GREEN + "✓ Senha gerada: " + BOLD + password + RESET);
        } else {
            password = passwordInput;
            var strength = validator.evaluateStrength(password);
            println(strengthLabel(strength));
        }

        String url = readInput("URL (opcional): ");
        String notes = readInput("Notas (opcional): ");

        try {
            var entry = addUseCase.execute(title, username, password, url, notes);
            println(GREEN + "✓ Entrada '" + entry.getTitle() + "' salva com sucesso!" + RESET);
        } catch (VaultException e) {
            println(RED + "✗ " + e.getMessage() + RESET);
        }
    }

    private void handleSearch() {
        String query = readInput("\nBuscar: ");
        var results = searchUseCase.execute(query);

        if (results.isEmpty()) {
            println(DIM + "Nenhum resultado para '" + query + "'." + RESET);
            return;
        }

        println(CYAN + BOLD + "\n═══ Resultados (" + results.size() + ") ═══" + RESET);
        results.forEach(this::printEntry);
    }

    private void handleDelete() {
        handleList();
        if (listUseCase.execute().isEmpty()) return;

        String id = readInput("\nID da entrada a deletar (ou 'cancelar'): ");
        if (id.equalsIgnoreCase("cancelar")) return;

        try {
            deleteUseCase.execute(id);
            println(GREEN + "✓ Entrada removida." + RESET);
        } catch (VaultException e) {
            println(RED + "✗ " + e.getMessage() + RESET);
        }
    }

    private void handleGeneratePassword() {
        String lengthStr = readInput("\nTamanho da senha (padrão: 20): ");
        int length = 20;
        try {
            if (!lengthStr.isBlank()) length = Integer.parseInt(lengthStr);
        } catch (NumberFormatException e) {
            println(YELLOW + "Tamanho inválido, usando 20." + RESET);
        }
        String generated = generateSecurePassword(length);
        println(GREEN + "Senha gerada: " + BOLD + generated + RESET);
    }

    private String generateSecurePassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}";
        var random = new java.security.SecureRandom();
        var sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void printEntry(PasswordEntry e) {
        println("""

                %s%s%s %s[%s]%s
                  Usuário : %s
                  Senha   : %s******%s
                  URL     : %s
                  Criado  : %s
                """.formatted(
                BOLD, e.getTitle(), RESET,
                DIM, e.getId().substring(0, 8), RESET,
                e.getUsername(),
                DIM, RESET,
                e.getUrl() != null ? e.getUrl() : "-",
                e.getCreatedAt().toLocalDate()
        ));
    }

    private void printMenu() {
        println("""

                %s%s╔══════════════════════════╗
                ║     🔐 Password Manager    ║
                ╚══════════════════════════╝%s
                  1. Listar senhas
                  2. Adicionar senha
                  3. Buscar
                  4. Deletar
                  5. Gerar senha
                  0. Sair
                """.formatted(CYAN, BOLD, RESET));
        System.out.print(BOLD + "Escolha: " + RESET);
    }

    private void printBanner() {
        println(CYAN + BOLD + """

                ██████╗  █████╗ ███████╗███████╗
                ██╔══██╗██╔══██╗██╔════╝██╔════╝
                ██████╔╝███████║███████╗███████╗
                ██╔═══╝ ██╔══██║╚════██║╚════██║
                ██║     ██║  ██║███████║███████║
                ╚═╝     ╚═╝  ╚═╝╚══════╝╚══════╝
                          Password Manager v1.0
                """ + RESET);
    }

    private String strengthLabel(PasswordValidator.PasswordStrength strength) {
        return switch (strength) {
            case WEAK -> RED + "⚠ Força da senha: Fraca" + RESET;
            case MEDIUM -> YELLOW + "◎ Força da senha: Média" + RESET;
            case STRONG -> GREEN + "✓ Força da senha: Forte" + RESET;
            case VERY_STRONG -> GREEN + BOLD + "★ Força da senha: Muito Forte" + RESET;
        };
    }

    private String readInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private char[] readPassword(String prompt) {
        var console = System.console();
        if (console != null) {
            return console.readPassword(prompt);
        }
        // Fallback para IDEs onde console é null
        System.out.print(prompt + "(visível - ambiente IDE) ");
        return scanner.nextLine().toCharArray();
    }

    private void println(String text) {
        System.out.println(text);
    }
}