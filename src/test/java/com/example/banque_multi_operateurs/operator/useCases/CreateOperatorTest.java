package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        String id = useCase.execute(new CreateOperatorCommand("BANK_A", "Bank A", OperatorType.BANK, "admin-1"));

        Operator operator = operatorRepository.findById(id).orElseThrow();
        assertEquals("BANK_A", operator.getCode());
        assertEquals("Bank A", operator.getName());
        assertEquals(OperatorType.BANK, operator.getType());
        assertEquals("admin-1", operator.getCreatedBy());
    }

    @Test
    void shouldRejectCodeAlreadyUsed() {
        useCase.execute(new CreateOperatorCommand("BANK_A", "Bank A", OperatorType.BANK, "admin-1"));
        CreateOperatorCommand duplicate =
                new CreateOperatorCommand("BANK_A", "Other bank", OperatorType.MOBILE_MONEY, "admin-1");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(duplicate));
        assertEquals("Bank A", operatorRepository.findByCode("BANK_A").orElseThrow().getName());
    }
}
