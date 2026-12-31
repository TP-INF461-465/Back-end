package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UpdateOperatorTest {

    private InMemoryOperatorRepository operatorRepository;
    private UpdateOperatorUseCase useCase;

    @BeforeEach
    void setUp() {
        operatorRepository = new InMemoryOperatorRepository();
        useCase = new UpdateOperatorUseCase(operatorRepository);
        operatorRepository.save(new Operator("1", "BANK_A", "Bank A", OperatorType.BANK, "admin-1"));
    }

    @Test
    void shouldUpdateOnlyTheName() {
        useCase.execute(new UpdateOperatorCommand("1", "New name"));

        Operator operator = operatorRepository.findById("1").orElseThrow();
        assertEquals("New name", operator.getName());
        assertEquals("BANK_A", operator.getCode());
        assertEquals(OperatorType.BANK, operator.getType());
        assertEquals("admin-1", operator.getCreatedBy());
    }

    @Test
    void shouldRejectUnknownOperator() {
        UpdateOperatorCommand command = new UpdateOperatorCommand("unknown", "New name");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }
}
