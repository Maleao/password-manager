package com.passwordmanager.api.controller;

import com.passwordmanager.api.dto.request.CreateVaultRequest;
import com.passwordmanager.api.dto.request.UnlockRequest;
import com.passwordmanager.api.dto.response.AuthResponse;
import com.passwordmanager.api.security.JwtService;
import com.passwordmanager.infrastructure.persistence.FileVaultRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final FileVaultRepository repository;
    private final JwtService jwtService;

    public AuthController(FileVaultRepository repository, JwtService jwtService) {
        this.repository = repository;
        this.jwtService = jwtService;
    }

    @GetMapping("/status")
    public ResponseEntity<AuthResponse> status() {
        if (repository.vaultExists()) {
            return ResponseEntity.ok(new AuthResponse(null, "VAULT_EXISTS"));
        }
        return ResponseEntity.ok(new AuthResponse(null, "NO_VAULT"));
    }

    @PostMapping("/create")
    public ResponseEntity<AuthResponse> createVault(@Valid @RequestBody CreateVaultRequest request) {
        if (repository.vaultExists()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(null, "Vault já existe. Use /unlock para abrir."));
        }

        repository.initializeVault(request.masterPassword().toCharArray());
        String token = jwtService.generateToken();
        return ResponseEntity.ok(new AuthResponse(token, "Vault criado com sucesso."));
    }

    @PostMapping("/unlock")
    public ResponseEntity<AuthResponse> unlock(@Valid @RequestBody UnlockRequest request) {
        repository.unlockVault(request.masterPassword().toCharArray());
        String token = jwtService.generateToken();
        return ResponseEntity.ok(new AuthResponse(token, "Vault desbloqueado."));
    }

    @PostMapping("/lock")
    public ResponseEntity<AuthResponse> lock() {
        repository.lock();
        return ResponseEntity.ok(new AuthResponse(null, "Vault bloqueado."));
    }
}