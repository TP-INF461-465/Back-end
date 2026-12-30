package com.example.banque_multi_operateurs.user.application.useCases;

import com.example.banque_multi_operateurs.user.domaine.model.Role;

public record CreateUserCommand(
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String clearPassword,
        Role role) {
}
