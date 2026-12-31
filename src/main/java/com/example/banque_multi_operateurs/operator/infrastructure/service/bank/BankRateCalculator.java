package com.example.banque_multi_operateurs.operator.infrastructure.service.bank;

import com.example.banque_multi_operateurs.operator.application.ports.out.RateCalculator;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BankRateCalculator implements RateCalculator {

    private final Operator operator;

    public BankRateCalculator(Operator operator) {
        this.operator = operator;
    }

    @Override
    public BigDecimal calculateFees(BigDecimal amount, TransactionType type) {
        BigDecimal rate = switch (type) {
            case DEPOSIT -> this.operator.getDepositRate();
            case WITHDRAWAL -> this.operator.getWithdrawalRate();
            case TRANSFER -> this.operator.getTransferRate();
        };

        // No cents in FCFA
        return amount.multiply(rate).setScale(0, RoundingMode.HALF_UP);
    }
}
