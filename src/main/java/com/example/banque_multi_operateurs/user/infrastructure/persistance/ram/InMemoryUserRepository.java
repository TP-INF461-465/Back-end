package com.example.banque_multi_operateurs.user.infrastructure.persistance.ram;

import com.example.banque_multi_operateurs.core.persistance.ram.InMemoryRepository;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

import java.util.List;
import java.util.Optional;

public class InMemoryUserRepository extends InMemoryRepository<User> implements UserRepository {

    @Override
    public Optional<User> findByEmail(Email email) {
        return this.entities.values().stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst();
    }

    @Override
    public boolean existsByEmail(Email email) {
        return this.findByEmail(email).isPresent();
    }

    @Override
    public List<User> findByRole(Role role) {
        return this.entities.values().stream()
                .filter(user -> user.getRole() == role)
                .toList();
    }
}
