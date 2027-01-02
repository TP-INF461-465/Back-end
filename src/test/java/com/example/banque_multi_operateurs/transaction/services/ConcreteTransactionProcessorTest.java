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
import com.example.banque_multi_operateurs.transaction.infrastructure.service.ConcreteTransactionProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConcreteTransactionProcessorTest {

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
        accountRepository.save(new Account("a", "0100000001", "user-1", "bank-a", "XAF", new BigDecimal("10000")));
        accountRepository.save(new Account("b", "0100000002", "user-2", "bank-a", "XAF", BigDecimal.ZERO));
    }

    @Test
    void shouldMoveMoneyAndComplete() {
        Transaction transaction = transfer("a", "b", "1000");

        processor().checkAccounts().checkBalance().transferMoney().process(transaction);

        assertEquals(new BigDecimal("9000"), balance("a"));
        assertEquals(new BigDecimal("1000"), balance("b"));
        assertEquals(TransactionStatus.COMPLETED,
                transactionRepository.findById("t-1").orElseThrow().getStatus());
    }

    @Test
    void shouldFailWithoutMovingMoneyWhenAStepRefuses() {
        Transaction transaction = transfer("a", "b", "10001");

        processor().checkBalance().transferMoney().process(transaction);

        assertEquals(new BigDecimal("10000"), balance("a"));
        assertEquals(BigDecimal.ZERO, balance("b"));
        assertEquals(TransactionStatus.FAILED,
                transactionRepository.findById("t-1").orElseThrow().getStatus());
    }

    @Test
    void shouldCreditTheAccountOfADeposit() {
        Transaction transaction = save(TransactionType.DEPOSIT, null, "b", "1000");

        processor().checkAccounts().checkBalance().transferMoney().process(transaction);

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("1000"), balance("b"));
    }

    @Test
    void shouldDebitTheAccountOfAWithdrawal() {
        Transaction transaction = save(TransactionType.WITHDRAWAL, "a", null, "1000");

        processor().checkAccounts().checkBalance().transferMoney().process(transaction);

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("9000"), balance("a"));
    }

    @Test
    void shouldNotProcessTwice() {
        Transaction transaction = transfer("a", "b", "1000");
        TransactionProcessor processor = processor().transferMoney();
        processor.process(transaction);

        assertThrows(IllegalStateException.class, () -> processor.process(transaction));
        assertEquals(new BigDecimal("9000"), balance("a"));
    }

    @Test
    void shouldRequireTheTransferStep() {
        Transaction transaction = transfer("a", "b", "1000");
        TransactionProcessor processor = processor().checkBalance();

        assertThrows(IllegalStateException.class, () -> processor.process(transaction));
        assertEquals(TransactionStatus.PENDING, transaction.getStatus());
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

    private TransactionProcessor processor() {
        return new ConcreteTransactionProcessor(transactionRepository,
                new GetAccountByIdUseCase(accountRepository),
                new DebitAccountUseCase(accountRepository),
                new CreditAccountUseCase(accountRepository),
                new GetOperatorByIdUseCase(operatorRepository),
                new ConcreteOperatorFactoryProvider(new ConsoleSmsService()));
    }
}
