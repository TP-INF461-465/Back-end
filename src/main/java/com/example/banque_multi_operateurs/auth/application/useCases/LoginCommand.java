package com.example.banque_multi_operateurs.auth.application.useCases;

public record LoginCommand(
        String email,
        String password) {
}
