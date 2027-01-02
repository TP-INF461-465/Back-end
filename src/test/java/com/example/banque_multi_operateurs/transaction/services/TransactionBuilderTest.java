package com.example.banque_multi_operateurs.transaction.services;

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
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import com.example.banque_multi_operateurs.transaction.infrastructure.persistance.ram.InMemoryTransactionRepository;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.InterTransactionBuilder;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.IntraTransactionBuilder;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.TransactionBuilder;
import com.example.banque_multi_operateurs.user.application.useCases.GetUserByIdUseCase;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionBuilderTest {

    private InMemoryTransactionRepository transactionRepository;
    private InMemoryAccountRepository accountRepository;
    private InMemoryOperatorRepository operatorRepository;

    @BeforeEach
    void setUp() {
        transactionRepository = new InMemoryTransactionRepository();
        accountRepository = new InMemoryAccountRepository();
        operatorRepository = new InMemoryOperatorRepository();

        operatorRepository.save(new Operator("bank-a", "BANK_A", "Bank A", OperatorType.BANK, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"),
                new BigDecimal("0.02"), "01"));
        operatorRepository.save(new Operator("mobile-a", "MOBILE_A", "Mobile A", OperatorType.MOBILE_MONEY, "admin-1",
                new BigDecimal("1000000"), BigDecimal.ZERO, new BigDecimal("0.01"),
                new BigDecimal("0.01"), "67"));
        accountRepository.save(new Account("a", "0100000001", "user-1", "bank-a", "XAF", new BigDecimal("10000")));
        accountRepository.save(new Account("b", "0100000002", "user-2", "bank-a", "XAF", BigDecimal.ZERO));
        accountRepository.save(new Account("m", "670000001", "user-3", "mobile-a", "XAF", BigDecimal.ZERO));
    }

    @Test
    void shouldMoveMoneyAndComplete() {
        Transaction transaction = transfer("a", "b", "1000");

        intra().checkAccounts().checkBalance().transferMoney().build().process(transaction);

        assertEquals(new BigDecimal("9000"), balance("a"));
        assertEquals(new BigDecimal("1000"), balance("b"));
        assertEquals(TransactionStatus.COMPLETED,
                transactionRepository.findById("t-1").orElseThrow().getStatus());
    }

    @Test
    void shouldFailWithoutMovingMoneyWhenAStepRefuses() {
        Transaction transaction = transfer("a", "b", "10001");

        intra().checkBalance().transferMoney().build().process(transaction);

        assertEquals(new BigDecimal("10000"), balance("a"));
        assertEquals(BigDecimal.ZERO, balance("b"));
        assertEquals(TransactionStatus.FAILED,
                transactionRepository.findById("t-1").orElseThrow().getStatus());
    }

    @Test
    void shouldCreditTheAccountOfADeposit() {
        Transaction transaction = save(TransactionType.DEPOSIT, null, "b", "1000");

        intra().checkAccounts().checkBalance().transferMoney().build().process(transaction);

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("1000"), balance("b"));
    }

    @Test
    void shouldDebitTheAccountOfAWithdrawal() {
        Transaction transaction = save(TransactionType.WITHDRAWAL, "a", null, "1000");

        intra().checkAccounts().checkBalance().transferMoney().build().process(transaction);

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("9000"), balance("a"));
    }

    @Test
    void shouldNotProcessTwice() {
        Transaction transaction = transfer("a", "b", "1000");
        TransactionProcessor processor = intra().transferMoney().build();
        processor.process(transaction);

        assertThrows(IllegalStateException.class, () -> processor.process(transaction));
        assertEquals(new BigDecimal("9000"), balance("a"));
    }

    @Test
    void shouldNotBuildWithoutTheTransferStep() {
        TransactionBuilder builder = intra().checkBalance();

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void shouldTransferBetweenTwoOperators() {
        Transaction transaction = transfer("a", "m", "1000");

        inter().checkAccounts().checkBalance().transferMoney().build().process(transaction);

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("9000"), balance("a"));
        assertEquals(new BigDecimal("1000"), balance("m"));
    }

    @Test
    void shouldRefuseTwoOperatorsInAnIntraTransaction() {
        Transaction transaction = transfer("a", "m", "1000");

        intra().checkAccounts().transferMoney().build().process(transaction);

        assertEquals(TransactionStatus.FAILED, transaction.getStatus());
        assertEquals(new BigDecimal("10000"), balance("a"));
    }

    @Test
    void shouldApplyTheOptionalSteps() {
        Transaction transaction = transfer("a", "m", "1000");

        inter().checkAccounts().checkLimit().checkBalance().transferMoney()
                .log().notifyClients().build().process(transaction);

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("9000"), balance("a"));
        assertEquals(new BigDecimal("1000"), balance("m"));
    }

    @Test
    void shouldRefuseAnAmountOverTheLimit() {
        Transaction transaction = transfer("a", "b", "5000001");

        // No checkBalance(): only the limit can refuse
        intra().checkLimit().transferMoney().build().process(transaction);

        assertEquals(TransactionStatus.FAILED, transaction.getStatus());
        assertEquals(new BigDecimal("10000"), balance("a"));
    }

    private BigDecimal balance(String accountId) {
        return accountRepository.findById(accountId).orElseThrow().getBalance();
    }

    private Transaction transfer(String sourceId, String destinationId, String amount) {
        return save(TransactionType.TRANSFER, sourceId, destinationId, amount);
    }

    private Transaction save(TransactionType type, String sourceId, String destinationId, String amount) {
        return transactionRepository.save(new Transaction("t-1", type, sourceId, destinationId,
                new BigDecimal(amount), "XAF", BigDecimal.ZERO, TransactionStatus.PENDING, Instant.now()));
    }

    private TransactionBuilder intra() {
        return new IntraTransactionBuilder(transactionRepository,
                new GetAccountByIdUseCase(accountRepository),
                new DebitAccountUseCase(accountRepository),
                new CreditAccountUseCase(accountRepository),
                new GetOperatorByIdUseCase(operatorRepository),
                new GetUserByIdUseCase(new InMemoryUserRepository()),
                new ConcreteOperatorFactoryProvider(new ConsoleSmsService()));
    }

    private TransactionBuilder inter() {
        return new InterTransactionBuilder(transactionRepository,
                new GetAccountByIdUseCase(accountRepository),
                new DebitAccountUseCase(accountRepository),
                new CreditAccountUseCase(accountRepository),
                new GetOperatorByIdUseCase(operatorRepository),
                new GetUserByIdUseCase(new InMemoryUserRepository()),
                new ConcreteOperatorFactoryProvider(new ConsoleSmsService()));
    }
}
