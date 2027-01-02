package com.example.banque_multi_operateurs.transaction.infrastructure.service;

import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;

/** Knows which steps to use, and in which order. */
public class TransactionDirector {

    private final IntraTransactionBuilder intraBuilder;
    private final InterTransactionBuilder interBuilder;

    public TransactionDirector(IntraTransactionBuilder intraBuilder, InterTransactionBuilder interBuilder) {
        this.intraBuilder = intraBuilder;
        this.interBuilder = interBuilder;
    }

    /** Short transaction, inside one operator. */
    public TransactionProcessor createIntraProcessor() {
        return intraBuilder
                .checkAccounts()
                .checkLimit()
                .checkBalance()
                .transferMoney()
                .log()
                .build();
    }

    /** Complete transaction, between two operators. */
    public TransactionProcessor createInterProcessor() {
        return interBuilder
                .checkAccounts()
                .checkLimit()
                .checkBalance()
                .transferMoney()
                .log()
                .notifyClients()
                .build();
    }
}
