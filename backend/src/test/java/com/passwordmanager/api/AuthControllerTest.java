package com.passwordmanager.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.passwordmanager.api.dto.request.CreateVaultRequest;
import com.passwordmanager.api.dto.request.UnlockRequest;
import com.passwordmanager.infrastructure.persistence.FileVaultRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "vault.path=vault-test.enc")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @AfterAll
    static void cleanup() throws Exception {
        Files.deleteIfExists(Path.of("vault-test.enc"));
    }

    @Test
    @Order(1)
    @DisplayName("GET /api/auth/status deve retornar NO_VAULT quando não existe")
    void statusNoVault() throws Exception {
        mockMvc.perform(get("/api/auth/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("NO_VAULT"));
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/auth/create deve criar vault e retornar token")
    void createVault() throws Exception {
        var request = new CreateVaultRequest("minhasenhamestra123");

        mockMvc.perform(post("/api/auth/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/auth/unlock com senha errada deve retornar 401")
    void unlockWrongPassword() throws Exception {
        var request = new UnlockRequest("senhaerrada999");

        mockMvc.perform(post("/api/auth/unlock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(4)
    @DisplayName("POST /api/auth/unlock com senha correta deve retornar token")
    void unlockCorrectPassword() throws Exception {
        var request = new UnlockRequest("minhasenhamestra123");

        mockMvc.perform(post("/api/auth/unlock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }
}