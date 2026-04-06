package com.passwordmanager.api.dto.response;

import com.passwordmanager.domain.entity.PasswordEntry;

import java.time.LocalDateTime;

public record PasswordEntryResponse(
        String id,
        String title,
        String username,
        String password,
        String url,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PasswordEntryResponse from(PasswordEntry entry) {
        return new PasswordEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getUsername(),
                entry.getPassword(),
                entry.getUrl(),
                entry.getNotes(),
                entry.getCreatedAt(),
                entry.getUpdatedAt()
        );
    }
}