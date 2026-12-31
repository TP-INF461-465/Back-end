package com.example.banque_multi_operateurs.operator.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "operators")
public class OperatorEntity {

    @Id
    private String id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OperatorType type;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "max_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal maxAmount;

    @Column(name = "deposit_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal depositRate;

    @Column(name = "withdrawal_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal withdrawalRate;

    @Column(name = "transfer_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal transferRate;

    @Column(name = "account_prefix", nullable = false)
    private String accountPrefix;

    /** Required by JPA. */
    protected OperatorEntity() {
    }

    public static OperatorEntity fromDomain(Operator operator) {
        OperatorEntity entity = new OperatorEntity();
        entity.id = operator.getId();
        entity.code = operator.getCode();
        entity.name = operator.getName();
        entity.type = operator.getType();
        entity.createdBy = operator.getCreatedBy();
        entity.maxAmount = operator.getMaxAmount();
        entity.depositRate = operator.getDepositRate();
        entity.withdrawalRate = operator.getWithdrawalRate();
        entity.transferRate = operator.getTransferRate();
        entity.accountPrefix = operator.getAccountPrefix();
        return entity;
    }

    public Operator toDomain() {
        return new Operator(id, code, name, type, createdBy,
                maxAmount, depositRate, withdrawalRate, transferRate, accountPrefix);
    }
}
