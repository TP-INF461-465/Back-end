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

/** Builds a transaction inside one operator: deposit, withdrawal, or transfer between two of its accounts. */
public class IntraTransactionBuilder extends TransactionBuilder {

    public IntraTransactionBuilder(TransactionRepository transactionRepository,
                                   GetAccountByIdUseCase getAccountByIdUseCase,
                                   DebitAccountUseCase debitAccountUseCase,
                                   CreditAccountUseCase creditAccountUseCase,
                                   GetOperatorByIdUseCase getOperatorByIdUseCase,
                                   GetUserByIdUseCase getUserByIdUseCase,
                                   OperatorFactoryProvider operatorFactoryProvider) {
        super(transactionRepository, getAccountByIdUseCase, debitAccountUseCase, creditAccountUseCase,
                getOperatorByIdUseCase, getUserByIdUseCase, operatorFactoryProvider);
    }

    /** The numbers must respect the rules of the operator, and both accounts of a transfer must belong to it. */
    @Override
    public TransactionBuilder checkAccounts() {
        steps.add(transaction -> {
            if (transaction.getType() == TransactionType.DEPOSIT) {
                checkAccountNumber(findAccount(transaction.getDestinationAccountId()));
                return;
            }

            Account source = findAccount(transaction.getSourceAccountId());
            checkAccountNumber(source);

            if (transaction.getType() == TransactionType.TRANSFER) {
                Account destination = findAccount(transaction.getDestinationAccountId());
                if (!source.getOperatorId().equals(destination.getOperatorId())) {
                    throw new IllegalArgumentException("The accounts must have the same operator");
                }
                checkAccountNumber(destination);
            }
        });
        return this;
    }
}
