package com.example.banque_multi_operateurs.account.useCases;

import com.example.banque_multi_operateurs.account.application.useCases.CreateAccountCommand;
import com.example.banque_multi_operateurs.account.application.useCases.CreateAccountUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.account.infrastructure.persistance.ram.InMemoryAccountRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import com.example.banque_multi_operateurs.operator.infrastructure.service.ConcreteOperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.ConsoleSmsService;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateAccountTest {

    private static final String BANK_NUMBER = "0123456789";
    private static final String PHONE_NUMBER = "677123456";

    private InMemoryAccountRepository accountRepository;
    private CreateAccountUseCase useCase;

    @BeforeEach
    void setUp() {
        accountRepository = new InMemoryAccountRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        InMemoryOperatorRepository operatorRepository = new InMemoryOperatorRepository();
        useCase = new CreateAccountUseCase(accountRepository, userRepository, operatorRepository,
                new ConcreteOperatorFactoryProvider(new ConsoleSmsService()));

        userRepository.save(new User("user-1", "Marie", "Dupont", new Email("marie@example.com"),
                "+237600000000", "hash", Role.CLIENT));
        operatorRepository.save(operator("bank-a", OperatorType.BANK, "01"));
        operatorRepository.save(operator("mobile-b", OperatorType.MOBILE_MONEY, "67"));
    }

    @Test
    void shouldCreateEmptyAccount() {
        String id = useCase.execute(new CreateAccountCommand(BANK_NUMBER, "user-1", "bank-a", "XAF"));

        Account account = accountRepository.findById(id).orElseThrow();
        assertEquals(BANK_NUMBER, account.getNumber());
        assertEquals("user-1", account.getUserId());
        assertEquals("bank-a", account.getOperatorId());
        assertEquals("XAF", account.getCurrency());
        assertEquals(BigDecimal.ZERO, account.getBalance());
    }

    /** Same code for both operators: only the operator id changes, and the rules follow. */
    @Test
    void shouldApplyTheRulesOfTheChosenOperator() {
        CreateAccountCommand phoneAtBank = new CreateAccountCommand(PHONE_NUMBER, "user-1", "bank-a", "XAF");
        CreateAccountCommand phoneAtMobile = new CreateAccountCommand(PHONE_NUMBER, "user-1", "mobile-b", "XAF");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(phoneAtBank));
        assertTrue(accountRepository.findByNumber(PHONE_NUMBER).isEmpty());

        useCase.execute(phoneAtMobile);
        assertEquals("mobile-b", accountRepository.findByNumber(PHONE_NUMBER).orElseThrow().getOperatorId());
    }

    @Test
    void shouldRejectNumberAlreadyUsed() {
        CreateAccountCommand command = new CreateAccountCommand(BANK_NUMBER, "user-1", "bank-a", "XAF");
        useCase.execute(command);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
        assertEquals(1, accountRepository.findByUserId("user-1").size());
    }

    @Test
    void shouldRejectUnknownUserOrOperator() {
        CreateAccountCommand unknownUser = new CreateAccountCommand(BANK_NUMBER, "unknown", "bank-a", "XAF");
        CreateAccountCommand unknownOperator = new CreateAccountCommand(BANK_NUMBER, "user-1", "unknown", "XAF");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(unknownUser));
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(unknownOperator));
    }

    private Operator operator(String id, OperatorType type, String accountPrefix) {
        return new Operator(id, id, id, type, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"),
                new BigDecimal("0.02"), accountPrefix);
    }
}
