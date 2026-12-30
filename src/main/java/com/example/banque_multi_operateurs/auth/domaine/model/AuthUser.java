package com.example.banque_multi_operateurs.auth.domaine.model;

import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

public record AuthUser(String id, Email email, Role role) {
    public AuthUser {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id must not be blank");
        }
        if (email == null) {
            throw new IllegalArgumentException("Email must not be null");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null");
        }
    }

    public static AuthUser from(User user) {
        return new AuthUser(user.getId(), user.getEmail(), user.getRole());
    }
}
