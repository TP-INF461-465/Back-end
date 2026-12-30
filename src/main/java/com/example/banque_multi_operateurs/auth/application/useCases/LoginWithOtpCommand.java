package com.example.banque_multi_operateurs.auth.application.useCases;

public record LoginWithOtpCommand(
        String email,
        String code) {
}
