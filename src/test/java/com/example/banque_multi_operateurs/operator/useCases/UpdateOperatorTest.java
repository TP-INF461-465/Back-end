package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UpdateOperatorTest {

    private InMemoryOperatorRepository operatorRepository;
    private UpdateOperatorUseCase useCase;

    @BeforeEach
    void setUp() {
        operatorRepository = new InMemoryOperatorRepository();
        useCase = new UpdateOperatorUseCase(operatorRepository);
        operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));
    }

    @Test
    void shouldUpdateNameLimitAndRates() {
        useCase.execute(new UpdateOperatorCommand("1", "New name",
                new BigDecimal("900000"), new BigDecimal("0.03"), new BigDecimal("0.04"), new BigDecimal("0.05")));

        Operator operator = operatorRepository.findById("1").orElseThrow();
        assertEquals("New name", operator.getName());
        assertEquals(new BigDecimal("900000"), operator.getMaxAmount());
        assertEquals(new BigDecimal("0.03"), operator.getDepositRate());
        assertEquals(new BigDecimal("0.04"), operator.getWithdrawalRate());
        assertEquals(new BigDecimal("0.05"), operator.getTransferRate());
        assertEquals("BANK_A", operator.getCode());
        assertEquals(OperatorType.BANK, operator.getType());
        assertEquals("admin-1", operator.getCreatedBy());
    }

    @Test
    void shouldRejectUnknownOperator() {
        UpdateOperatorCommand command = new UpdateOperatorCommand("unknown", "New name",
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }

    private Operator operator(String id, String code, String name, OperatorType type) {
        return new Operator(id, code, name, type, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "");
    }
}
