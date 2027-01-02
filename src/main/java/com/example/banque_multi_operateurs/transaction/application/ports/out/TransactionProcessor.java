package com.example.banque_multi_operateurs.transaction.application.ports.out;

import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;

/**
 * Each step method adds one step and returns the processor, so the calls can be chained.
 * The steps are only executed by process(), in the order they were added.
 */
public interface TransactionProcessor {

    TransactionProcessor checkAccounts();

    TransactionProcessor checkBalance();

    TransactionProcessor transferMoney();

    void process(Transaction transaction);
}
