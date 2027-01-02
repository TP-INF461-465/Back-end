package com.example.banque_multi_operateurs.transaction.application.useCases;

import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdCommand;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.ports.out.RateCalculator;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class CreateTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final GetAccountByIdUseCase getAccountByIdUseCase;
    private final GetOperatorByIdUseCase getOperatorByIdUseCase;
    private final OperatorFactoryProvider operatorFactoryProvider;

    public CreateTransactionUseCase(TransactionRepository transactionRepository,
                                    GetAccountByIdUseCase getAccountByIdUseCase,
                                    GetOperatorByIdUseCase getOperatorByIdUseCase,
                                    OperatorFactoryProvider operatorFactoryProvider) {
        this.transactionRepository = transactionRepository;
        this.getAccountByIdUseCase = getAccountByIdUseCase;
        this.getOperatorByIdUseCase = getOperatorByIdUseCase;
        this.operatorFactoryProvider = operatorFactoryProvider;
    }

    public String execute(CreateTransactionCommand command) {
        Account account = findMainAccount(command);
        BigDecimal fees = calculateFees(account, command);

        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                command.type(),
                command.sourceAccountId(),
                command.destinationAccountId(),
                command.amount(),
                account.getCurrency(),
                fees,
                TransactionStatus.PENDING,
                Instant.now());

        return transactionRepository.save(transaction).getId();
    }

    /** The source account, or the destination for a deposit: it gives the currency and the operator. */
    private Account findMainAccount(CreateTransactionCommand command) {
        String accountId = command.sourceAccountId();
        if (accountId == null) {
            accountId = command.destinationAccountId();
        }
        if (accountId == null) {
            throw new IllegalArgumentException("At least one account is required");
        }
        return getAccountByIdUseCase.execute(new GetAccountByIdCommand(accountId));
    }

    private BigDecimal calculateFees(Account account, CreateTransactionCommand command) {
        Operator operator = getOperatorByIdUseCase.execute(new GetOperatorByIdCommand(account.getOperatorId()));
        RateCalculator calculator = operatorFactoryProvider.getFactory(operator).createRateCalculator();
        return calculator.calculateFees(command.amount(), command.type());
    }
}
