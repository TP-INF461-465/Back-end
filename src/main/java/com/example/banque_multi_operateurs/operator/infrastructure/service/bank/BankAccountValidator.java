package com.example.banque_multi_operateurs.operator.infrastructure.service.bank;

import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;

import java.math.BigDecimal;

public class BankAccountValidator implements AccountValidator {

    private static final int ACCOUNT_NUMBER_LENGTH = 10;

    private final Operator operator;

    public BankAccountValidator(Operator operator) {
        this.operator = operator;
    }

    @Override
    public boolean validateAccount(String accountNumber) {
        return accountNumber != null
                && accountNumber.matches("[0-9]{" + ACCOUNT_NUMBER_LENGTH + "}")
                && accountNumber.startsWith(this.operator.getAccountPrefix());
    }

    /** Same limit for every type of transaction. */
    @Override
    public boolean validateAmount(BigDecimal amount, TransactionType type) {
        return amount.signum() > 0 && amount.compareTo(this.operator.getMaxAmount()) <= 0;
    }
}
