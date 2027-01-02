package com.example.banque_multi_operateurs.transaction.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.core.persistance.sql.SQLRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Declared as a bean in TransactionConfiguration. */
@Transactional
public class SQLTransactionRepository extends SQLRepository<Transaction, TransactionEntity>
        implements TransactionRepository {

    public SQLTransactionRepository(EntityManager entityManager) {
        super(entityManager, TransactionEntity.class, TransactionEntity::fromDomain, TransactionEntity::toDomain);
    }

    @Override
    public List<Transaction> findByAccountId(String accountId) {
        return this.entityManager
                .createQuery("SELECT t FROM TransactionEntity t WHERE t.sourceAccountId = :accountId "
                        + "OR t.destinationAccountId = :accountId ORDER BY t.createdAt DESC", TransactionEntity.class)
                .setParameter("accountId", accountId)
                .getResultStream()
                .map(this.toDomain)
                .toList();
    }

    @Override
    public List<Transaction> findByStatus(TransactionStatus status) {
        return this.entityManager
                .createQuery("SELECT t FROM TransactionEntity t WHERE t.status = :status "
                        + "ORDER BY t.createdAt", TransactionEntity.class)
                .setParameter("status", status)
                .getResultStream()
                .map(this.toDomain)
                .toList();
    }
}
