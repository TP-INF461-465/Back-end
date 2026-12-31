package com.example.banque_multi_operateurs.operator.application.ports.out;

import java.math.BigDecimal;

/** Same access to the system of every operator. */
public interface ExternalAdapter {

    boolean accountExists(String accountNumber);

    /** Returns false when the operator refuses, e.g. not enough money. */
    boolean debit(String accountNumber, BigDecimal amount);

    boolean credit(String accountNumber, BigDecimal amount);

    BigDecimal getBalance(String accountNumber);
}
