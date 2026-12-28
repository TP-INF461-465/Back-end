package com.example.banque_multi_operateurs.user.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.core.persistance.sql.SQLRepository;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Declared as a bean in UserConfiguration. */
@Transactional
public class SQLUserRepository extends SQLRepository<User, UserEntity> implements UserRepository {

    public SQLUserRepository(EntityManager entityManager) {
        super(entityManager, UserEntity.class, UserEntity::fromDomain, UserEntity::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return this.entityManager
                .createQuery("SELECT u FROM UserEntity u WHERE u.email = :email", UserEntity.class)
                .setParameter("email", email.value())
                .getResultStream()
                .findFirst()
                .map(this.toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return this.findByEmail(email).isPresent();
    }

    @Override
    public List<User> findByRole(Role role) {
        return this.entityManager
                .createQuery("SELECT u FROM UserEntity u WHERE u.role = :role", UserEntity.class)
                .setParameter("role", role)
                .getResultStream()
                .map(this.toDomain)
                .toList();
    }
}
