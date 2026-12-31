package com.example.banque_multi_operateurs.operator.infrastructure.service.mobileMoney;

import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;

import java.math.BigDecimal;

public class MobileMoneyAccountValidator implements AccountValidator {

    /** The account number is a phone number. */
    private static final String PHONE_NUMBER_FORMAT = "6[0-9]{8}";

    private final Operator operator;

    public MobileMoneyAccountValidator(Operator operator) {
        this.operator = operator;
    }

    @Override
    public boolean validateAccount(String accountNumber) {
        return accountNumber != null
                && accountNumber.matches(PHONE_NUMBER_FORMAT)
                && accountNumber.startsWith(this.operator.getAccountPrefix());
    }

    /** Same limit for every type of transaction. */
    @Override
    public boolean validateAmount(BigDecimal amount, TransactionType type) {
        return amount.signum() > 0 && amount.compareTo(this.operator.getMaxAmount()) <= 0;
    }
}
