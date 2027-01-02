package com.example.banque_multi_operateurs.transaction.infrastructure.service;

import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;

/** Executes the steps prepared by a TransactionBuilder. */
public class ConcreteTransactionProcessor implements TransactionProcessor {

    private final TransactionRepository transactionRepository;
    private final List<Consumer<Transaction>> steps;

    public ConcreteTransactionProcessor(TransactionRepository transactionRepository,
                                        List<Consumer<Transaction>> steps) {
        this.transactionRepository = transactionRepository;
        // A copy: using the builder again does not change this processor
        this.steps = List.copyOf(steps);
    }

    /** All or nothing in the database: never a debit without its credit. */
    @Override
    @Transactional
    public void process(Transaction transaction) {
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalStateException("Transaction already processed: " + transaction.getId());
        }

        try {
            for (Consumer<Transaction> step : steps) {
                step.accept(transaction);
            }
            transaction.complete();
        } catch (IllegalArgumentException refused) {
            transaction.fail();
        }

        transactionRepository.update(transaction);
    }
}
