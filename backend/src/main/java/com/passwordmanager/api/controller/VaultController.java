package com.passwordmanager.api.controller;

import com.passwordmanager.api.dto.request.PasswordEntryRequest;
import com.passwordmanager.api.dto.response.PasswordEntryResponse;
import com.passwordmanager.application.usecase.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vault")
public class VaultController {

    private final AddPasswordUseCase addUseCase;
    private final ListPasswordsUseCase listUseCase;
    private final DeletePasswordUseCase deleteUseCase;
    private final SearchPasswordUseCase searchUseCase;

    public VaultController(AddPasswordUseCase addUseCase,
                           ListPasswordsUseCase listUseCase,
                           DeletePasswordUseCase deleteUseCase,
                           SearchPasswordUseCase searchUseCase) {
        this.addUseCase = addUseCase;
        this.listUseCase = listUseCase;
        this.deleteUseCase = deleteUseCase;
        this.searchUseCase = searchUseCase;
    }

    @GetMapping("/entries")
    public ResponseEntity<List<PasswordEntryResponse>> listAll() {
        var entries = listUseCase.execute().stream()
                .map(PasswordEntryResponse::from)
                .toList();
        return ResponseEntity.ok(entries);
    }

    @GetMapping("/entries/search")
    public ResponseEntity<List<PasswordEntryResponse>> search(@RequestParam String q) {
        var results = searchUseCase.execute(q).stream()
                .map(PasswordEntryResponse::from)
                .toList();
        return ResponseEntity.ok(results);
    }

    @PostMapping("/entries")
    public ResponseEntity<PasswordEntryResponse> add(@Valid @RequestBody PasswordEntryRequest request) {
        var entry = addUseCase.execute(
                request.title(),
                request.username(),
                request.password(),
                request.url(),
                request.notes()
        );
        return ResponseEntity.ok(PasswordEntryResponse.from(entry));
    }

    @DeleteMapping("/entries/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        deleteUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}