package com.example.banque_multi_operateurs.account.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.core.persistance.sql.SQLRepository;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Declared as a bean in AccountConfiguration. */
@Transactional
public class SQLAccountRepository extends SQLRepository<Account, AccountEntity> implements AccountRepository {

    public SQLAccountRepository(EntityManager entityManager) {
        super(entityManager, AccountEntity.class, AccountEntity::fromDomain, AccountEntity::toDomain);
    }

    @Override
    public Optional<Account> findByNumber(String number) {
        return this.entityManager
                .createQuery("SELECT a FROM AccountEntity a WHERE a.number = :number", AccountEntity.class)
                .setParameter("number", number)
                .getResultStream()
                .findFirst()
                .map(this.toDomain);
    }

    @Override
    public List<Account> findByUserId(String userId) {
        return this.entityManager
                .createQuery("SELECT a FROM AccountEntity a WHERE a.userId = :userId", AccountEntity.class)
                .setParameter("userId", userId)
                .getResultStream()
                .map(this.toDomain)
                .toList();
    }
}
