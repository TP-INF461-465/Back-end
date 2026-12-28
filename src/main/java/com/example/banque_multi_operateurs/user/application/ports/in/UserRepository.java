package com.example.banque_multi_operateurs.user.application.ports.in;

import com.example.banque_multi_operateurs.core.application.ports.in.GenericRepository;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends GenericRepository<User> {

    Optional<User> findByEmail(Email email);

    boolean existsByEmail(Email email);

    List<User> findByRole(Role role);
}
