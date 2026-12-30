package com.example.banque_multi_operateurs.auth.domaine.model;

import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;

import java.time.Instant;

public class Otp extends BaseEntity {

    private final String userId;
    private final String code;
    private final Instant expiresAt;

    public Otp(String id, String userId, String code, Instant expiresAt) {
        super(id);
        this.userId = userId;
        this.code = code;
        this.expiresAt = expiresAt;
    }

    public String getUserId() { return userId; }
    public String getCode() { return code; }
    public Instant getExpiresAt() { return expiresAt; }

    public boolean isExpired() {
        return !Instant.now().isBefore(expiresAt);
    }

}
