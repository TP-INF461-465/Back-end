package com.example.banque_multi_operateurs.transaction.application.useCases;

import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;

import java.util.List;

public class GetAccountTransactionsUseCase {

    private final TransactionRepository transactionRepository;

    public GetAccountTransactionsUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> execute(GetAccountTransactionsCommand command) {
        return transactionRepository.findByAccountId(command.accountId());
    }
}
