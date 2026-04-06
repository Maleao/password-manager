package com.passwordmanager.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class PasswordEntry {
    
    private final String id;
    private String title;
    private String username;
    private String password;
    private String url;
    private String notes;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PasswordEntry(String title, String username, String password, String url, String notes) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.username = username;
        this.password = password;
        this.url = url;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Deserialização!!
    public PasswordEntry(String id, String title, String username, String password,
                         String url, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.username = username;
        this.password = password;
        this.url = url;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void update(String title, String username, String password, String url, String notes) {
        this.title = title;
        this.username = username;
        this.password = password;
        this.url = url;
        this.notes = notes;
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getUrl() { return url; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public String toString() {
        return "PasswordEntry{id='%s', title='%s', username='%s', url='%s'}"
                .formatted(id, title, username, url);
    }

}
