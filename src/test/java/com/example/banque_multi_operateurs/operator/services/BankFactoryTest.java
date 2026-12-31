package com.example.banque_multi_operateurs.operator.services;

import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.application.ports.out.RateCalculator;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.operator.infrastructure.service.bank.BankFactory;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankFactoryTest {

    private static final String ACCOUNT = "0123456789";

    private List<String> sentSms;
    private SmsService smsService;
    private BankFactory factory;

    @BeforeEach
    void setUp() {
        sentSms = new ArrayList<>();
        smsService = (sender, recipient, message) -> sentSms.add(sender + " -> " + recipient + ": " + message);
        factory = new BankFactory(bank("BANK_A", "Bank A", "0.02", "01"), smsService);
    }

    @Test
    void shouldValidateAccountAndAmount() {
        AccountValidator validator = factory.createAccountValidator();

        assertTrue(validator.validateAccount(ACCOUNT));
        assertFalse(validator.validateAccount("677123456"));
        assertTrue(validator.validateAmount(new BigDecimal("5000000"), TransactionType.TRANSFER));
        assertFalse(validator.validateAmount(new BigDecimal("5000001"), TransactionType.TRANSFER));
        assertFalse(validator.validateAmount(BigDecimal.ZERO, TransactionType.TRANSFER));
    }

    @Test
    void shouldCalculateFees() {
        RateCalculator calculator = factory.createRateCalculator();
        BigDecimal amount = new BigDecimal("10000");

        assertEquals(new BigDecimal("0"), calculator.calculateFees(amount, TransactionType.DEPOSIT));
        assertEquals(new BigDecimal("100"), calculator.calculateFees(amount, TransactionType.WITHDRAWAL));
        assertEquals(new BigDecimal("200"), calculator.calculateFees(amount, TransactionType.TRANSFER));
    }

    @Test
    void shouldNotifyClientWithTheNameOfEachBank() {
        User client = new User("1", "Marie", "Dupont", new Email("marie@example.com"),
                "+237600000000", "hash", Role.CLIENT);

        BankFactory otherFactory = new BankFactory(bank("BANK_B", "Bank B", "0.05", "02"), smsService);

        factory.createNotificationModule().notifyClient(client, "Hello");
        otherFactory.createNotificationModule().notifyClient(client, "Hello");

        assertEquals(List.of(
                "Bank A -> +237600000000: Hello",
                "Bank B -> +237600000000: Hello"), sentSms);
    }

    @Test
    void shouldUseTheRulesOfEachBank() {
        BankFactory otherFactory = new BankFactory(bank("BANK_B", "Bank B", "0.05", "02"), smsService);

        assertEquals(new BigDecimal("500"), otherFactory.createRateCalculator()
                .calculateFees(new BigDecimal("10000"), TransactionType.TRANSFER));
        assertFalse(otherFactory.createAccountValidator().validateAccount(ACCOUNT));
        assertTrue(otherFactory.createAccountValidator().validateAccount("0223456789"));
    }

    private Operator bank(String code, String name, String transferRate, String accountPrefix) {
        return new Operator(code, code, name, OperatorType.BANK, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"),
                new BigDecimal(transferRate), accountPrefix);
    }
}
