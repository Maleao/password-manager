package com.passwordmanager.api.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UnlockRequest(
        @NotBlank(message = "A senha mestra é obrigatória")
        String masterPassword
) {}