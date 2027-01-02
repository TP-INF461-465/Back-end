package com.example.banque_multi_operateurs.transaction.application.useCases;

import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdCommand;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;

public class ProcessTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final GetAccountByIdUseCase getAccountByIdUseCase;
    private final TransactionProcessor intraProcessor;
    private final TransactionProcessor interProcessor;

    public ProcessTransactionUseCase(TransactionRepository transactionRepository,
                                     GetAccountByIdUseCase getAccountByIdUseCase,
                                     TransactionProcessor intraProcessor,
                                     TransactionProcessor interProcessor) {
        this.transactionRepository = transactionRepository;
        this.getAccountByIdUseCase = getAccountByIdUseCase;
        this.intraProcessor = intraProcessor;
        this.interProcessor = interProcessor;
    }

    public Transaction execute(ProcessTransactionCommand command) {
        Transaction transaction = transactionRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + command.id()));

        chooseProcessor(transaction).process(transaction);

        return transaction;
    }

    private TransactionProcessor chooseProcessor(Transaction transaction) {
        if (transaction.getType() == TransactionType.TRANSFER && hasTwoOperators(transaction)) {
            return interProcessor;
        }
        return intraProcessor;
    }

    private boolean hasTwoOperators(Transaction transaction) {
        try {
            Account source = findAccount(transaction.getSourceAccountId());
            Account destination = findAccount(transaction.getDestinationAccountId());
            return !source.getOperatorId().equals(destination.getOperatorId());
        } catch (IllegalArgumentException accountNotFound) {
            // The processor will find the same problem and mark the transaction as FAILED
            return false;
        }
    }

    private Account findAccount(String accountId) {
        return getAccountByIdUseCase.execute(new GetAccountByIdCommand(accountId));
    }
}
