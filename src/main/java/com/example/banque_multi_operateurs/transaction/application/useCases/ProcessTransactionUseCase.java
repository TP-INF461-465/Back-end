package com.example.banque_multi_operateurs.transaction.application.useCases;

import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;

public class ProcessTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final TransactionProcessor transactionProcessor;

    public ProcessTransactionUseCase(TransactionRepository transactionRepository,
                                     TransactionProcessor transactionProcessor) {
        this.transactionRepository = transactionRepository;
        this.transactionProcessor = transactionProcessor;
    }

    public Transaction execute(ProcessTransactionCommand command) {
        Transaction transaction = transactionRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + command.id()));

        transactionProcessor.process(transaction);

        return transaction;
    }
}
