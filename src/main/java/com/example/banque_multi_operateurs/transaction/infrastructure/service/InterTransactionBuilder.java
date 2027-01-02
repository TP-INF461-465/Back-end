package com.example.banque_multi_operateurs.transaction.infrastructure.service;

import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.user.application.useCases.GetUserByIdUseCase;

/** Builds a transfer between two different operators. */
public class InterTransactionBuilder extends TransactionBuilder {

    public InterTransactionBuilder(TransactionRepository transactionRepository,
                                   GetAccountByIdUseCase getAccountByIdUseCase,
                                   DebitAccountUseCase debitAccountUseCase,
                                   CreditAccountUseCase creditAccountUseCase,
                                   GetOperatorByIdUseCase getOperatorByIdUseCase,
                                   GetUserByIdUseCase getUserByIdUseCase,
                                   OperatorFactoryProvider operatorFactoryProvider) {
        super(transactionRepository, getAccountByIdUseCase, debitAccountUseCase, creditAccountUseCase,
                getOperatorByIdUseCase, getUserByIdUseCase, operatorFactoryProvider);
    }

    /** Each number must respect the rules of its own operator, and the operators must be different. */
    @Override
    public TransactionBuilder checkAccounts() {
        steps.add(transaction -> {
            if (transaction.getType() != TransactionType.TRANSFER) {
                throw new IllegalArgumentException("Only a transfer can have two operators");
            }
            Account source = findAccount(transaction.getSourceAccountId());
            Account destination = findAccount(transaction.getDestinationAccountId());

            if (source.getOperatorId().equals(destination.getOperatorId())) {
                throw new IllegalArgumentException("The accounts must have different operators");
            }
            checkAccountNumber(source);
            checkAccountNumber(destination);
        });
        return this;
    }
}
