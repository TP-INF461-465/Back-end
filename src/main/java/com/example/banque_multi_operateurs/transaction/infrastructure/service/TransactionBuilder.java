package com.example.banque_multi_operateurs.transaction.infrastructure.service;

import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountCommand;
import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountCommand;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdCommand;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.core.service.EventManager;
import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactory;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.user.application.useCases.GetUserByIdCommand;
import com.example.banque_multi_operateurs.user.application.useCases.GetUserByIdUseCase;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Builds the processing of a transaction step by step.
 * Each method only adds its step to the list: nothing is executed here.
 */
public abstract class TransactionBuilder {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionBuilder.class);

    private final TransactionRepository transactionRepository;
    private final GetAccountByIdUseCase getAccountByIdUseCase;
    private final DebitAccountUseCase debitAccountUseCase;
    private final CreditAccountUseCase creditAccountUseCase;
    private final GetOperatorByIdUseCase getOperatorByIdUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final OperatorFactoryProvider operatorFactoryProvider;

    protected final List<Consumer<Transaction>> steps = new ArrayList<>();
    private boolean movesMoney = false;

    protected TransactionBuilder(TransactionRepository transactionRepository,
                                 GetAccountByIdUseCase getAccountByIdUseCase,
                                 DebitAccountUseCase debitAccountUseCase,
                                 CreditAccountUseCase creditAccountUseCase,
                                 GetOperatorByIdUseCase getOperatorByIdUseCase,
                                 GetUserByIdUseCase getUserByIdUseCase,
                                 OperatorFactoryProvider operatorFactoryProvider) {
        this.transactionRepository = transactionRepository;
        this.getAccountByIdUseCase = getAccountByIdUseCase;
        this.debitAccountUseCase = debitAccountUseCase;
        this.creditAccountUseCase = creditAccountUseCase;
        this.getOperatorByIdUseCase = getOperatorByIdUseCase;
        this.getUserByIdUseCase = getUserByIdUseCase;
        this.operatorFactoryProvider = operatorFactoryProvider;
    }


    public abstract TransactionBuilder checkAccounts();


    /** The amount must respect the limit of the operator. */
    public TransactionBuilder checkLimit() {
        steps.add(transaction -> {
            Account account = findMainAccount(transaction);
            AccountValidator validator = findFactory(account).createAccountValidator();
            if (!validator.validateAmount(transaction.getAmount(), transaction.getType())) {
                throw new IllegalArgumentException("Amount over the limit of the operator");
            }
        });
        return this;
    }

    /** The source must have enough money for the amount and the fees. */
    public TransactionBuilder checkBalance() {
        steps.add(transaction -> {
            // A deposit has no source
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

    /** Debits the source (amount and fees) and credits the destination. */
    public TransactionBuilder transferMoney() {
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

    /** Writes the transaction in the console and publishes it in the event manager. */
    public TransactionBuilder log() {
        steps.add(transaction -> {
            String event = "Transaction " + transaction.getId() + ": " + transaction.getType()
                    + " of " + transaction.getAmount() + " " + transaction.getCurrency()
                    + ", fees " + transaction.getTotalFees();
            LOGGER.info(event);
            EventManager.getInstance().publish(event);
        });
        return this;
    }

    /** Sends an SMS to the owner of each account, in the name of its operator. */
    public TransactionBuilder notifyClients() {
        steps.add(transaction -> {
            String amount = transaction.getAmount() + " " + transaction.getCurrency();
            if (transaction.getSourceAccountId() != null) {
                Account source = findAccount(transaction.getSourceAccountId());
                notifyOwner(source, amount + " debited, fees: " + transaction.getTotalFees());
            }
            if (transaction.getDestinationAccountId() != null) {
                Account destination = findAccount(transaction.getDestinationAccountId());
                notifyOwner(destination, amount + " received");
            }
        });
        return this;
    }

    /** Ends the chain: returns a processor that will execute the steps in this order. */
    public TransactionProcessor build() {
        if (!movesMoney) {
            throw new IllegalStateException("transferMoney() is missing");
        }
        return new ConcreteTransactionProcessor(transactionRepository, steps);
    }

    // ---- Tools for the steps

    protected Account findAccount(String accountId) {
        return getAccountByIdUseCase.execute(new GetAccountByIdCommand(accountId));
    }

    protected OperatorFactory findFactory(Account account) {
        Operator operator = getOperatorByIdUseCase.execute(new GetOperatorByIdCommand(account.getOperatorId()));
        return operatorFactoryProvider.getFactory(operator);
    }

    /** The account number must respect the rules of its operator. */
    protected void checkAccountNumber(Account account) {
        AccountValidator validator = findFactory(account).createAccountValidator();
        if (!validator.validateAccount(account.getNumber())) {
            throw new IllegalArgumentException("Invalid account number: " + account.getNumber());
        }
    }

    /** The source account, or the destination for a deposit. */
    private Account findMainAccount(Transaction transaction) {
        if (transaction.getSourceAccountId() != null) {
            return findAccount(transaction.getSourceAccountId());
        }
        return findAccount(transaction.getDestinationAccountId());
    }

    private void checkCurrency(Account account, Transaction transaction) {
        if (!account.getCurrency().equals(transaction.getCurrency())) {
            throw new IllegalArgumentException("Currency not supported by account " + account.getNumber());
        }
    }

    private BigDecimal totalToDebit(Transaction transaction) {
        return transaction.getAmount().add(transaction.getTotalFees());
    }

    /** The money has already moved: an SMS that cannot be sent must not cancel the transaction. */
    private void notifyOwner(Account account, String message) {
        try {
            User owner = getUserByIdUseCase.execute(new GetUserByIdCommand(account.getUserId()));
            findFactory(account).createNotificationModule().notifyClient(owner, message);
        } catch (RuntimeException exception) {
            LOGGER.warn("Notification not sent for account {}", account.getId(), exception);
        }
    }
}
