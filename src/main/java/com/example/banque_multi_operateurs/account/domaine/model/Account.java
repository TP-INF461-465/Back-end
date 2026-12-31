package com.example.banque_multi_operateurs.account.domaine.model;

import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;

import java.math.BigDecimal;

public class Account extends BaseEntity {

    private final String number;
    private final String userId;
    private final String operatorId;
    /** Currency code, e.g. XAF. */
    private final String currency;
    private BigDecimal balance;

    public Account(String id, String number, String userId, String operatorId,
                   String currency, BigDecimal balance) {
        super(id);
        this.number = number;
        this.userId = userId;
        this.operatorId = operatorId;
        this.currency = currency;
        this.balance = balance;
    }

    public String getNumber() { return number; }
    public String getUserId() { return userId; }
    public String getOperatorId() { return operatorId; }
    public String getCurrency() { return currency; }
    public BigDecimal getBalance() { return balance; }

    public void debit(BigDecimal amount) {
        checkPositive(amount);
        if (balance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        balance = balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        checkPositive(amount);
        balance = balance.add(amount);
    }

    private void checkPositive(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

}
