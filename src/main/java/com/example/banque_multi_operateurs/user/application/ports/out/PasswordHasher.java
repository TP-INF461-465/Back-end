package com.example.banque_multi_operateurs.user.application.ports.out;

public interface PasswordHasher {
    public String hash(String password);
    public boolean match(String clearPassword, String hashPassword);
}
