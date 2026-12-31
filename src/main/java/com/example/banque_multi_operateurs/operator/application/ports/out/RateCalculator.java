package com.example.banque_multi_operateurs.operator.application.ports.out;

import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;

import java.math.BigDecimal;

public interface RateCalculator {

    BigDecimal calculateFees(BigDecimal amount, TransactionType type);
}
