package com.example.banque_multi_operateurs.operator.infrastructure.service.mobileMoney;

import com.example.banque_multi_operateurs.operator.application.ports.out.ExternalAdapter;

import java.math.BigDecimal;

/** TODO: use our own accounts once the account module exists. */
public class MobileMoneyExternalAdapter implements ExternalAdapter {

    @Override
    public boolean accountExists(String accountNumber) {
        throw new UnsupportedOperationException("Accounts are not available yet");
    }

    @Override
    public boolean debit(String accountNumber, BigDecimal amount) {
        throw new UnsupportedOperationException("Accounts are not available yet");
    }

    @Override
    public boolean credit(String accountNumber, BigDecimal amount) {
        throw new UnsupportedOperationException("Accounts are not available yet");
    }

    @Override
    public BigDecimal getBalance(String accountNumber) {
        throw new UnsupportedOperationException("Accounts are not available yet");
    }
}
