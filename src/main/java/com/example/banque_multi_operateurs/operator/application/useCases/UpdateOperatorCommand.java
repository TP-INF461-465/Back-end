package com.example.banque_multi_operateurs.operator.application.useCases;

import java.math.BigDecimal;

public record UpdateOperatorCommand(
        String id,
        String name,
        BigDecimal maxAmount,
        BigDecimal depositRate,
        BigDecimal withdrawalRate,
        BigDecimal transferRate) {
}
