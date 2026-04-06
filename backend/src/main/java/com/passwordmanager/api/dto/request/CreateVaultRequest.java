package com.passwordmanager.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateVaultRequest (

    @NotBlank(message = "A senha mestra é obrigatória")
    @Size(min = 12, message = "A senha mestra deve ter pelo menos 12 caracteres")
    String masterPassword

    ) {}

