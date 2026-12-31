package com.example.banque_multi_operateurs.operator.application.ports.out;

import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;

import java.math.BigDecimal;

public interface AccountValidator {

    /** Checks the format of the number only, not that the account exists. */
    boolean validateAccount(String accountNumber);

    boolean validateAmount(BigDecimal amount, TransactionType type);
}
