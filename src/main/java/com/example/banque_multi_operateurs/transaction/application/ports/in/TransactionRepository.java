package com.example.banque_multi_operateurs.transaction.application.ports.in;

import com.example.banque_multi_operateurs.core.application.ports.in.GenericRepository;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;

import java.util.List;

public interface TransactionRepository extends GenericRepository<Transaction> {

    /** Transactions where the account is the source or the destination, newest first. */
    List<Transaction> findByAccountId(String accountId);

    /** Oldest first. */
    List<Transaction> findByStatus(TransactionStatus status);
}
