package com.example.banque_multi_operateurs.account.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.account.domaine.model.Account;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    private String id;

    @Column(nullable = false, unique = true)
    private String number;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "operator_id", nullable = false)
    private String operatorId;

    @Column(nullable = false)
    private String currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    /** Required by JPA. */
    protected AccountEntity() {
    }

    public static AccountEntity fromDomain(Account account) {
        AccountEntity entity = new AccountEntity();
        entity.id = account.getId();
        entity.number = account.getNumber();
        entity.userId = account.getUserId();
        entity.operatorId = account.getOperatorId();
        entity.currency = account.getCurrency();
        entity.balance = account.getBalance();
        return entity;
    }

    public Account toDomain() {
        return new Account(id, number, userId, operatorId, currency, balance);
    }
}
