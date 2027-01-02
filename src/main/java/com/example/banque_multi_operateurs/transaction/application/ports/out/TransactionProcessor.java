package com.example.banque_multi_operateurs.transaction.application.ports.out;

import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;

public interface TransactionProcessor {

    void process(Transaction transaction);
}
