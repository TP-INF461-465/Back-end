package com.example.banque_multi_operateurs.auth.infrastructure.persistance.ram;

import com.example.banque_multi_operateurs.auth.application.ports.out.TokenBlacklist;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTokenBlacklist implements TokenBlacklist {
    /** Thread-safe: several requests read and write it at the same time. */
    private final Set<String> revokedTokens = ConcurrentHashMap.newKeySet();

    @Override
    public void revoke(String token) {
        this.revokedTokens.add(token);
    }

    @Override
    public boolean isRevoked(String token) {
        return this.revokedTokens.contains(token);
    }
}
