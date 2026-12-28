package com.example.banque_multi_operateurs.auth.application.ports.out;

public interface TokenBlacklist {
    void revoke(String token);
    boolean isRevoked(String token);
}
