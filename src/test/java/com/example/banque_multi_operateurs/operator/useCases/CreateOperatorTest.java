package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateOperatorTest {

    private InMemoryOperatorRepository operatorRepository;
    private CreateOperatorUseCase useCase;

    @BeforeEach
    void setUp() {
        operatorRepository = new InMemoryOperatorRepository();
        useCase = new CreateOperatorUseCase(operatorRepository);
    }

    @Test
    void shouldCreateOperator() {
        String id = useCase.execute(command("BANK_A", "Bank A", OperatorType.BANK));

        Operator operator = operatorRepository.findById(id).orElseThrow();
        assertEquals("BANK_A", operator.getCode());
        assertEquals("Bank A", operator.getName());
        assertEquals(OperatorType.BANK, operator.getType());
        assertEquals("admin-1", operator.getCreatedBy());
        assertEquals(new BigDecimal("5000000"), operator.getMaxAmount());
        assertEquals(BigDecimal.ZERO, operator.getDepositRate());
        assertEquals(new BigDecimal("0.01"), operator.getWithdrawalRate());
        assertEquals(new BigDecimal("0.02"), operator.getTransferRate());
        assertEquals("01", operator.getAccountPrefix());
    }

    @Test
    void shouldRejectCodeAlreadyUsed() {
        useCase.execute(command("BANK_A", "Bank A", OperatorType.BANK));
        CreateOperatorCommand duplicate =
                command("BANK_A", "Other bank", OperatorType.MOBILE_MONEY);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(duplicate));
        assertEquals("Bank A", operatorRepository.findByCode("BANK_A").orElseThrow().getName());
    }

    private CreateOperatorCommand command(String code, String name, OperatorType type) {
        return new CreateOperatorCommand(code, name, type, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "01");
    }
}
