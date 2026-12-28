package com.example.banque_multi_operateurs.auth.infrastructure.service;

import com.example.banque_multi_operateurs.auth.application.ports.out.AuthContext;
import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class SpringSecurityAuthContext implements AuthContext {

    @Override
    public boolean isAuthenticated() {
        return getUser().isPresent();
    }

    @Override
    public Optional<AuthUser> getUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof AuthUser authUser)) {
            return Optional.empty();
        }

        return Optional.of(authUser);
    }
}
