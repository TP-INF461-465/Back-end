package com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.auth.application.ports.out.TokenBlacklist;

import java.time.Instant;

public class SQLTokenBlacklist implements TokenBlacklist {
    private final SQLTokenBlacklistAccessor accessor;

    public SQLTokenBlacklist(SQLTokenBlacklistAccessor accessor) {
        this.accessor = accessor;
    }

    @Override
    public void revoke(String token) {
        this.accessor.save(new TokenBlacklistEntity(token, Instant.now()));
    }

    @Override
    public boolean isRevoked(String token) {
        return this.accessor.existsById(token);
    }
}
