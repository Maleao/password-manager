package com.passwordmanager.infrastructure.persistence;

import com.passwordmanager.domain.entity.PasswordEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Estrutura serializada para JSON antes de criptografar.
 */
public class VaultData {

    private String version;
    private byte[] masterPasswordHash;
    private byte[] hashSalt;
    private byte[] keySalt;
    private List<PasswordEntry> entries;

    public VaultData() {
        this.version = "1.0";
        this.entries = new ArrayList<>();
    }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public byte[] getMasterPasswordHash() { return masterPasswordHash; }
    public void setMasterPasswordHash(byte[] masterPasswordHash) { this.masterPasswordHash = masterPasswordHash; }

    public byte[] getHashSalt() { return hashSalt; }
    public void setHashSalt(byte[] hashSalt) { this.hashSalt = hashSalt; }

    public byte[] getKeySalt() { return keySalt; }
    public void setKeySalt(byte[] keySalt) { this.keySalt = keySalt; }

    public List<PasswordEntry> getEntries() { return entries; }
    public void setEntries(List<PasswordEntry> entries) { this.entries = entries; }
}