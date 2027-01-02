package com.example.banque_multi_operateurs.transaction.useCases;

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
import com.example.banque_multi_operateurs.transaction.application.useCases.CreateTransactionCommand;
import com.example.banque_multi_operateurs.transaction.application.useCases.CreateTransactionUseCase;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import com.example.banque_multi_operateurs.transaction.infrastructure.persistance.ram.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateTransactionTest {

    private InMemoryTransactionRepository transactionRepository;
    private InMemoryAccountRepository accountRepository;
    private CreateTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        transactionRepository = new InMemoryTransactionRepository();
        accountRepository = new InMemoryAccountRepository();
        InMemoryOperatorRepository operatorRepository = new InMemoryOperatorRepository();
        useCase = new CreateTransactionUseCase(
                transactionRepository,
                new GetAccountByIdUseCase(accountRepository),
                new GetOperatorByIdUseCase(operatorRepository),
                new ConcreteOperatorFactoryProvider(new ConsoleSmsService()));

        operatorRepository.save(operator("bank-a", OperatorType.BANK, "0.02"));
        operatorRepository.save(operator("mobile-b", OperatorType.MOBILE_MONEY, "0.01"));
        accountRepository.save(new Account("a", "0100000001", "user-1", "bank-a", "XAF", new BigDecimal("50000")));
        accountRepository.save(new Account("b", "677000001", "user-2", "mobile-b", "XAF", new BigDecimal("50000")));
    }

    @Test
    void shouldCreatePendingTransactionWithoutMovingMoney() {
        String id = useCase.execute(
                new CreateTransactionCommand(TransactionType.TRANSFER, "a", "b", new BigDecimal("10000")));

        Transaction transaction = transactionRepository.findById(id).orElseThrow();
        assertEquals(TransactionStatus.PENDING, transaction.getStatus());
        assertEquals("XAF", transaction.getCurrency());
        assertEquals(new BigDecimal("200"), transaction.getTotalFees());
        assertEquals(new BigDecimal("50000"), accountRepository.findById("a").orElseThrow().getBalance());
    }

    @Test
    void shouldUseTheRateOfTheSourceOperator() {
        String id = useCase.execute(
                new CreateTransactionCommand(TransactionType.TRANSFER, "b", "a", new BigDecimal("10000")));

        assertEquals(new BigDecimal("100"), transactionRepository.findById(id).orElseThrow().getTotalFees());
    }

    @Test
    void shouldRejectAccountsThatDoNotMatchTheType() {
        BigDecimal amount = new BigDecimal("10000");
        CreateTransactionCommand depositWithSource =
                new CreateTransactionCommand(TransactionType.DEPOSIT, "a", "b", amount);
        CreateTransactionCommand transferToItself =
                new CreateTransactionCommand(TransactionType.TRANSFER, "a", "a", amount);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(depositWithSource));
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(transferToItself));
        assertTrue(transactionRepository.findByStatus(TransactionStatus.PENDING).isEmpty());
    }

    private Operator operator(String id, OperatorType type, String transferRate) {
        return new Operator(id, id, id, type, "admin-1", new BigDecimal("5000000"), BigDecimal.ZERO,
                new BigDecimal("0.01"), new BigDecimal(transferRate), "");
    }
}
