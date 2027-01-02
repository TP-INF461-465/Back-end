package com.example.banque_multi_operateurs.transaction.application.useCases;

import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;

public class GetTransactionByIdUseCase {

    private final TransactionRepository transactionRepository;

    public GetTransactionByIdUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction execute(GetTransactionByIdCommand command) {
        return transactionRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + command.id()));
    }
}
