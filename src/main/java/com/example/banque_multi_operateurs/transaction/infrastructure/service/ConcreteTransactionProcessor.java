package com.example.banque_multi_operateurs.transaction.infrastructure.service;

import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountCommand;
import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountCommand;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdCommand;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ConcreteTransactionProcessor implements TransactionProcessor {

    private final TransactionRepository transactionRepository;
    private final GetAccountByIdUseCase getAccountByIdUseCase;
    private final DebitAccountUseCase debitAccountUseCase;
    private final CreditAccountUseCase creditAccountUseCase;
    private final GetOperatorByIdUseCase getOperatorByIdUseCase;
    private final OperatorFactoryProvider operatorFactoryProvider;

    private final List<Consumer<Transaction>> steps = new ArrayList<>();
    private boolean movesMoney = false;

    public ConcreteTransactionProcessor(TransactionRepository transactionRepository,
                                        GetAccountByIdUseCase getAccountByIdUseCase,
                                        DebitAccountUseCase debitAccountUseCase,
                                        CreditAccountUseCase creditAccountUseCase,
                                        GetOperatorByIdUseCase getOperatorByIdUseCase,
                                        OperatorFactoryProvider operatorFactoryProvider) {
        this.transactionRepository = transactionRepository;
        this.getAccountByIdUseCase = getAccountByIdUseCase;
        this.debitAccountUseCase = debitAccountUseCase;
        this.creditAccountUseCase = creditAccountUseCase;
        this.getOperatorByIdUseCase = getOperatorByIdUseCase;
        this.operatorFactoryProvider = operatorFactoryProvider;
    }

    @Override
    public TransactionProcessor checkAccounts() {
        steps.add(transaction -> {
            checkAccount(transaction.getSourceAccountId());
            checkAccount(transaction.getDestinationAccountId());
        });
        return this;
    }

    @Override
    public TransactionProcessor checkBalance() {
        steps.add(transaction -> {
            if (transaction.getSourceAccountId() == null) {
                return;
            }
            Account source = findAccount(transaction.getSourceAccountId());
            if (source.getBalance().compareTo(totalToDebit(transaction)) < 0) {
                throw new IllegalArgumentException("Insufficient balance");
            }
        });
        return this;
    }

    @Override
    public TransactionProcessor transferMoney() {
        if (movesMoney) {
            throw new IllegalStateException("transferMoney() must be called only once");
        }
        movesMoney = true;
        steps.add(transaction -> {
            String sourceId = transaction.getSourceAccountId();
            String destinationId = transaction.getDestinationAccountId();

            // Check both accounts before moving any money
            if (sourceId != null) {
                checkCurrency(findAccount(sourceId), transaction);
            }
            if (destinationId != null) {
                checkCurrency(findAccount(destinationId), transaction);
            }

            if (sourceId != null) {
                debitAccountUseCase.execute(new DebitAccountCommand(sourceId, totalToDebit(transaction)));
            }
            if (destinationId != null) {
                creditAccountUseCase.execute(new CreditAccountCommand(destinationId, transaction.getAmount()));
            }
        });
        return this;
    }

    /** All or nothing in the database: never a debit without its credit. */
    @Override
    @Transactional
    public void process(Transaction transaction) {
        if (!movesMoney) {
            throw new IllegalStateException("transferMoney() is missing");
        }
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

    private void checkAccount(String accountId) {
        if (accountId == null) {
            return;
        }
        Account account = findAccount(accountId);
        Operator operator = getOperatorByIdUseCase.execute(new GetOperatorByIdCommand(account.getOperatorId()));

        AccountValidator validator = operatorFactoryProvider.getFactory(operator).createAccountValidator();
        if (!validator.validateAccount(account.getNumber())) {
            throw new IllegalArgumentException("Invalid account number: " + account.getNumber());
        }
    }

    private void checkCurrency(Account account, Transaction transaction) {
        if (!account.getCurrency().equals(transaction.getCurrency())) {
            throw new IllegalArgumentException("Currency not supported by account " + account.getNumber());
        }
    }

    private Account findAccount(String accountId) {
        return getAccountByIdUseCase.execute(new GetAccountByIdCommand(accountId));
    }

    private BigDecimal totalToDebit(Transaction transaction) {
        return transaction.getAmount().add(transaction.getTotalFees());
    }
}
