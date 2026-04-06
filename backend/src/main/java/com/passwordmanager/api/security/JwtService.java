package com.passwordmanager.api.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    // Subject fixo — só existe um usuário: o dono do vault
    private static final String VAULT_OWNER = "vault-owner";

    public JwtService(@Value("${jwt.expiration}") long expirationMs) {
        // Gera uma chave segura em memória a cada vez que o app sobe.
        // Como o app é local e de sessão única, isso é suficiente.
        this.signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        this.expirationMs = expirationMs;
    }

    public String generateToken() {
        return Jwts.builder()
                .subject(VAULT_OWNER)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}