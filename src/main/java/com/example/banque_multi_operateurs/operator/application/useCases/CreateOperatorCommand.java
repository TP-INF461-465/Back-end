package com.example.banque_multi_operateurs.operator.application.useCases;

import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;

import java.math.BigDecimal;

public record CreateOperatorCommand(
        String code,
        String name,
        OperatorType type,
        String createdBy,
        BigDecimal maxAmount,
        BigDecimal depositRate,
        BigDecimal withdrawalRate,
        BigDecimal transferRate,
        String accountPrefix) {
}
