package com.example.banque_multi_operateurs.auth.application.ports.out;

import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;

import java.util.Optional;

public interface AuthContext {
    public boolean isAuthenticated();
    public Optional<AuthUser> getUser();
}
