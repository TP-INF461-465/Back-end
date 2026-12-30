package com.example.banque_multi_operateurs.user.application.useCases;

public record UpdateUserCommand(
        String id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber) {
}
