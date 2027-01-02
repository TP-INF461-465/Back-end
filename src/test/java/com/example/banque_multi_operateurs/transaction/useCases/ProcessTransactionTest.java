package com.example.banque_multi_operateurs.transaction.useCases;

import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.account.infrastructure.persistance.ram.InMemoryAccountRepository;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import com.example.banque_multi_operateurs.operator.infrastructure.service.ConcreteOperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.ConsoleSmsService;
import com.example.banque_multi_operateurs.transaction.application.useCases.ProcessTransactionCommand;
import com.example.banque_multi_operateurs.transaction.application.useCases.ProcessTransactionUseCase;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import com.example.banque_multi_operateurs.transaction.infrastructure.persistance.ram.InMemoryTransactionRepository;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.InterTransactionBuilder;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.IntraTransactionBuilder;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.TransactionDirector;
import com.example.banque_multi_operateurs.user.application.useCases.GetUserByIdUseCase;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProcessTransactionTest {

    private InMemoryTransactionRepository transactionRepository;
    private InMemoryAccountRepository accountRepository;
    private ProcessTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        transactionRepository = new InMemoryTransactionRepository();
        accountRepository = new InMemoryAccountRepository();
        InMemoryOperatorRepository operatorRepository = new InMemoryOperatorRepository();

        GetAccountByIdUseCase getAccountById = new GetAccountByIdUseCase(accountRepository);
        DebitAccountUseCase debitAccount = new DebitAccountUseCase(accountRepository);
        CreditAccountUseCase creditAccount = new CreditAccountUseCase(accountRepository);
        GetOperatorByIdUseCase getOperatorById = new GetOperatorByIdUseCase(operatorRepository);
        GetUserByIdUseCase getUserById = new GetUserByIdUseCase(new InMemoryUserRepository());
        ConcreteOperatorFactoryProvider factoryProvider = new ConcreteOperatorFactoryProvider(new ConsoleSmsService());

        IntraTransactionBuilder intraBuilder = new IntraTransactionBuilder(transactionRepository,
                getAccountById, debitAccount, creditAccount, getOperatorById, getUserById, factoryProvider);
        InterTransactionBuilder interBuilder = new InterTransactionBuilder(transactionRepository,
                getAccountById, debitAccount, creditAccount, getOperatorById, getUserById, factoryProvider);
        TransactionDirector director = new TransactionDirector(intraBuilder, interBuilder);

        useCase = new ProcessTransactionUseCase(transactionRepository, getAccountById,
                director.createIntraProcessor(), director.createInterProcessor());

        operatorRepository.save(new Operator("bank-a", "BANK_A", "Bank A", OperatorType.BANK, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "01"));
        operatorRepository.save(new Operator("mobile-a", "MOBILE_A", "Mobile A", OperatorType.MOBILE_MONEY, "admin-1",
                new BigDecimal("1000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.01"), "67"));
        accountRepository.save(new Account("a", "0100000001", "user-1", "bank-a", "XAF", new BigDecimal("10200")));
        accountRepository.save(new Account("b", "0100000002", "user-2", "bank-a", "XAF", BigDecimal.ZERO));
        accountRepository.save(new Account("m", "670000001", "user-3", "mobile-a", "XAF", BigDecimal.ZERO));
    }

    @Test
    void shouldDebitTheAmountAndTheFees() {
        saveTransfer("b", "10000", "200");

        Transaction transaction = useCase.execute(new ProcessTransactionCommand("t-1"));

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("0"), balance("a"));
        assertEquals(new BigDecimal("10000"), balance("b"));
    }

    @Test
    void shouldFailWhenTheBalanceDoesNotCoverTheFees() {
        saveTransfer("b", "10000", "201");

        Transaction transaction = useCase.execute(new ProcessTransactionCommand("t-1"));

        assertEquals(TransactionStatus.FAILED, transaction.getStatus());
        assertEquals(new BigDecimal("10200"), balance("a"));
        assertEquals(BigDecimal.ZERO, balance("b"));
    }

    @Test
    void shouldTransferBetweenTwoOperators() {
        saveTransfer("m", "10000", "200");

        Transaction transaction = useCase.execute(new ProcessTransactionCommand("t-1"));

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("0"), balance("a"));
        assertEquals(new BigDecimal("10000"), balance("m"));
    }

    @Test
    void shouldFailWhenTheDestinationDoesNotExist() {
        saveTransfer("unknown", "10000", "200");

        Transaction transaction = useCase.execute(new ProcessTransactionCommand("t-1"));

        assertEquals(TransactionStatus.FAILED, transaction.getStatus());
        assertEquals(new BigDecimal("10200"), balance("a"));
    }

    @Test
    void shouldRejectUnknownTransaction() {
        ProcessTransactionCommand command = new ProcessTransactionCommand("unknown");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }

    private BigDecimal balance(String accountId) {
        return accountRepository.findById(accountId).orElseThrow().getBalance();
    }

    private void saveTransfer(String destinationId, String amount, String fees) {
        transactionRepository.save(new Transaction("t-1", TransactionType.TRANSFER, "a", destinationId,
                new BigDecimal(amount), "XAF", new BigDecimal(fees), TransactionStatus.PENDING, Instant.now()));
    }
}
