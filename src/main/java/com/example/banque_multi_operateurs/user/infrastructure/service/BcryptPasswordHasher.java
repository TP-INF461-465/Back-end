package com.example.banque_multi_operateurs.user.infrastructure.service;

import com.example.banque_multi_operateurs.user.application.ports.out.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptPasswordHasher implements PasswordHasher {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(String password) {
        return this.encoder.encode(password);
    }

    @Override
    public boolean match(String clearPassword, String hashPassword) {
        return this.encoder.matches(clearPassword, hashPassword);
    }
}
