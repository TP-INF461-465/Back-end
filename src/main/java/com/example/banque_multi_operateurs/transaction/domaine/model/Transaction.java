package com.example.banque_multi_operateurs.transaction.domaine.model;

import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction extends BaseEntity {

    private final TransactionType type;
    /** Null for a deposit. */
    private final String sourceAccountId;
    /** Null for a withdrawal. */
    private final String destinationAccountId;
    private final BigDecimal amount;
    /** Currency of the amount and of the fees. */
    private final String currency;
    private final Instant createdAt;
    private BigDecimal totalFees;
    private TransactionStatus status;

    public Transaction(String id, TransactionType type, String sourceAccountId, String destinationAccountId,
                       BigDecimal amount, String currency, BigDecimal totalFees,
                       TransactionStatus status, Instant createdAt) {
        super(id);
        this.type = type;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.currency = currency;
        this.totalFees = totalFees;
        this.status = status;
        this.createdAt = createdAt;
        checkAmount();
        checkAccounts();
    }

    public TransactionType getType() { return type; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public BigDecimal getTotalFees() { return totalFees; }
    public TransactionStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    /** Can be called several times: the fees are added together. */
    public void addFees(BigDecimal fees) {
        checkPending();
        if (fees.signum() < 0) {
            throw new IllegalArgumentException("Fees must not be negative");
        }
        totalFees = totalFees.add(fees);
    }

    public void complete() {
        checkPending();
        status = TransactionStatus.COMPLETED;
    }

    public void fail() {
        checkPending();
        status = TransactionStatus.FAILED;
    }

    private void checkAmount() {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    private void checkAccounts() {
        boolean hasSource = sourceAccountId != null;
        boolean hasDestination = destinationAccountId != null;

        boolean valid = switch (type) {
            case DEPOSIT -> !hasSource && hasDestination;
            case WITHDRAWAL -> hasSource && !hasDestination;
            case TRANSFER -> hasSource && hasDestination && !sourceAccountId.equals(destinationAccountId);
        };

        if (!valid) {
            throw new IllegalArgumentException("Invalid accounts for a " + type);
        }
    }

    private void checkPending() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException("Transaction is already finished: " + status);
        }
    }

}
