package com.example.banque_multi_operateurs.transaction.application.useCases;

import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;

import java.math.BigDecimal;

public record CreateTransactionCommand(
        TransactionType type,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount) {
}
