package com.example.banque_multi_operateurs.transaction.useCases;

import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.account.infrastructure.persistance.ram.InMemoryAccountRepository;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import com.example.banque_multi_operateurs.operator.infrastructure.service.ConcreteOperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.ConsoleSmsService;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.application.useCases.ProcessTransactionCommand;
import com.example.banque_multi_operateurs.transaction.application.useCases.ProcessTransactionUseCase;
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

class ProcessTransactionTest {

    private InMemoryTransactionRepository transactionRepository;
    private InMemoryAccountRepository accountRepository;
    private ProcessTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        transactionRepository = new InMemoryTransactionRepository();
        accountRepository = new InMemoryAccountRepository();
        TransactionProcessor processor = new ConcreteTransactionProcessor(transactionRepository,
                new GetAccountByIdUseCase(accountRepository),
                new DebitAccountUseCase(accountRepository),
                new CreditAccountUseCase(accountRepository),
                new GetOperatorByIdUseCase(new InMemoryOperatorRepository()),
                new ConcreteOperatorFactoryProvider(new ConsoleSmsService()))
                .checkBalance()
                .transferMoney();
        useCase = new ProcessTransactionUseCase(transactionRepository, processor);

        accountRepository.save(new Account("a", "0100000001", "user-1", "bank-a", "XAF", new BigDecimal("10200")));
        accountRepository.save(new Account("b", "0100000002", "user-2", "bank-a", "XAF", BigDecimal.ZERO));
    }

    @Test
    void shouldDebitTheAmountAndTheFees() {
        saveTransfer("10000", "200");

        Transaction transaction = useCase.execute(new ProcessTransactionCommand("t-1"));

        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("0"), balance("a"));
        assertEquals(new BigDecimal("10000"), balance("b"));
    }

    @Test
    void shouldFailWhenTheBalanceDoesNotCoverTheFees() {
        saveTransfer("10000", "201");

        Transaction transaction = useCase.execute(new ProcessTransactionCommand("t-1"));

        assertEquals(TransactionStatus.FAILED, transaction.getStatus());
        assertEquals(new BigDecimal("10200"), balance("a"));
        assertEquals(BigDecimal.ZERO, balance("b"));
    }

    @Test
    void shouldRejectUnknownTransaction() {
        ProcessTransactionCommand command = new ProcessTransactionCommand("unknown");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }

    private BigDecimal balance(String accountId) {
        return accountRepository.findById(accountId).orElseThrow().getBalance();
    }

    private void saveTransfer(String amount, String fees) {
        transactionRepository.save(new Transaction("t-1", TransactionType.TRANSFER, "a", "b",
                new BigDecimal(amount), "XAF", new BigDecimal(fees), TransactionStatus.PENDING, Instant.now()));
    }
}
