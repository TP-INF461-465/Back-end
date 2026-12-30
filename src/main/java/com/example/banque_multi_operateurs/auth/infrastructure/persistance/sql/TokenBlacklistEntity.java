package com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "token_blacklist")
public class TokenBlacklistEntity {

    @Id
    @Column(length = 1024)
    private String token;

    @Column(name = "revoked_at", nullable = false)
    private Instant revokedAt;

    protected TokenBlacklistEntity() {
    }

    public TokenBlacklistEntity(String token, Instant revokedAt) {
        this.token = token;
        this.revokedAt = revokedAt;
    }

    public String getToken() { return token; }
    public Instant getRevokedAt() { return revokedAt; }
}
