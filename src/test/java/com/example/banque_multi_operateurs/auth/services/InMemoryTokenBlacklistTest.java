package com.example.banque_multi_operateurs.auth.services;

import com.example.banque_multi_operateurs.auth.infrastructure.persistance.ram.InMemoryTokenBlacklist;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTokenBlacklistTest {

    private final InMemoryTokenBlacklist tokenBlacklist = new InMemoryTokenBlacklist();

    @Test
    void shouldRevokeToken() {
        tokenBlacklist.revoke("token");

        assertTrue(tokenBlacklist.isRevoked("token"));
    }

    @Test
    void shouldNotRevokeOtherTokens() {
        tokenBlacklist.revoke("token");

        assertFalse(tokenBlacklist.isRevoked("other-token"));
    }
}
