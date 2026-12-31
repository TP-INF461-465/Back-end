package com.example.banque_multi_operateurs.operator.services;

import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.application.ports.out.RateCalculator;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.operator.infrastructure.service.mobileMoney.MobileMoneyFactory;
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

class MobileMoneyFactoryTest {

    private List<String> sentSms;
    private MobileMoneyFactory factory;

    @BeforeEach
    void setUp() {
        sentSms = new ArrayList<>();
        Operator operator = new Operator("1", "MOBILE_B", "Mobile B", OperatorType.MOBILE_MONEY, "admin-1",
                new BigDecimal("500000"), BigDecimal.ZERO, new BigDecimal("0.02"),
                new BigDecimal("0.01"), "67");
        factory = new MobileMoneyFactory(operator,
                (sender, recipient, message) -> sentSms.add(sender + " -> " + recipient + ": " + message));
    }

    @Test
    void shouldValidatePhoneNumberAndAmount() {
        AccountValidator validator = factory.createAccountValidator();

        assertTrue(validator.validateAccount("677123456"));
        assertFalse(validator.validateAccount("699123456"));
        assertFalse(validator.validateAccount("0123456789"));
        assertTrue(validator.validateAmount(new BigDecimal("500000"), TransactionType.TRANSFER));
        assertFalse(validator.validateAmount(new BigDecimal("500001"), TransactionType.TRANSFER));
    }

    @Test
    void shouldCalculateFees() {
        RateCalculator calculator = factory.createRateCalculator();
        BigDecimal amount = new BigDecimal("10000");

        assertEquals(new BigDecimal("0"), calculator.calculateFees(amount, TransactionType.DEPOSIT));
        assertEquals(new BigDecimal("200"), calculator.calculateFees(amount, TransactionType.WITHDRAWAL));
        assertEquals(new BigDecimal("100"), calculator.calculateFees(amount, TransactionType.TRANSFER));
    }

    @Test
    void shouldNotifyClientBySms() {
        User client = new User("1", "Marie", "Dupont", new Email("marie@example.com"),
                "+237600000000", "hash", Role.CLIENT);

        factory.createNotificationModule().notifyClient(client, "Hello");

        assertEquals(List.of("Mobile B -> +237600000000: Hello"), sentSms);
    }
}
