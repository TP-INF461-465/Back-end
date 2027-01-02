package com.example.banque_multi_operateurs.transaction.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    /** Null for a deposit. */
    @Column(name = "source_account_id")
    private String sourceAccountId;

    /** Null for a withdrawal. */
    @Column(name = "destination_account_id")
    private String destinationAccountId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String currency;

    @Column(name = "total_fees", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalFees;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Required by JPA. */
    protected TransactionEntity() {
    }

    public static TransactionEntity fromDomain(Transaction transaction) {
        TransactionEntity entity = new TransactionEntity();
        entity.id = transaction.getId();
        entity.type = transaction.getType();
        entity.sourceAccountId = transaction.getSourceAccountId();
        entity.destinationAccountId = transaction.getDestinationAccountId();
        entity.amount = transaction.getAmount();
        entity.currency = transaction.getCurrency();
        entity.totalFees = transaction.getTotalFees();
        entity.status = transaction.getStatus();
        entity.createdAt = transaction.getCreatedAt();
        return entity;
    }

    public Transaction toDomain() {
        return new Transaction(id, type, sourceAccountId, destinationAccountId,
                amount, currency, totalFees, status, createdAt);
    }
}
