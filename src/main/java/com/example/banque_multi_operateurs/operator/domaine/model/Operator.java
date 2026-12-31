package com.example.banque_multi_operateurs.operator.domaine.model;

import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;

import java.math.BigDecimal;

public class Operator extends BaseEntity {

    private final String code;
    private final OperatorType type;
    /** Id of the user who created the operator. */
    private final String createdBy;
    /** First digits of the account numbers, empty when there is no prefix. */
    private final String accountPrefix;
    private String name;
    private BigDecimal maxAmount;
    /** Rates between 0 and 1: 0.01 is 1%. */
    private BigDecimal depositRate;
    private BigDecimal withdrawalRate;
    private BigDecimal transferRate;

    public Operator(String id, String code, String name, OperatorType type, String createdBy,
                    BigDecimal maxAmount, BigDecimal depositRate, BigDecimal withdrawalRate,
                    BigDecimal transferRate, String accountPrefix) {
        super(id);
        this.code = code;
        this.name = name;
        this.type = type;
        this.createdBy = createdBy;
        this.maxAmount = maxAmount;
        this.depositRate = depositRate;
        this.withdrawalRate = withdrawalRate;
        this.transferRate = transferRate;
        this.accountPrefix = accountPrefix == null ? "" : accountPrefix;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public OperatorType getType() { return type; }
    public String getCreatedBy() { return createdBy; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public BigDecimal getDepositRate() { return depositRate; }
    public BigDecimal getWithdrawalRate() { return withdrawalRate; }
    public BigDecimal getTransferRate() { return transferRate; }
    public String getAccountPrefix() { return accountPrefix; }

    public void setName(String name) {
        this.name = name;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }

    public void setDepositRate(BigDecimal depositRate) {
        this.depositRate = depositRate;
    }

    public void setWithdrawalRate(BigDecimal withdrawalRate) {
        this.withdrawalRate = withdrawalRate;
    }

    public void setTransferRate(BigDecimal transferRate) {
        this.transferRate = transferRate;
    }

}
