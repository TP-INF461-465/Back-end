package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.operator.application.useCases.DeleteOperatorCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.DeleteOperatorUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteOperatorTest {

    private InMemoryOperatorRepository operatorRepository;
    private DeleteOperatorUseCase useCase;

    @BeforeEach
    void setUp() {
        operatorRepository = new InMemoryOperatorRepository();
        useCase = new DeleteOperatorUseCase(operatorRepository);
        operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));
    }

    @Test
    void shouldDeleteOperator() {
        useCase.execute(new DeleteOperatorCommand("1"));

        assertTrue(operatorRepository.findById("1").isEmpty());
    }

    @Test
    void shouldRejectUnknownOperator() {
        DeleteOperatorCommand command = new DeleteOperatorCommand("unknown");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
        assertTrue(operatorRepository.findById("1").isPresent());
    }

    private Operator operator(String id, String code, String name, OperatorType type) {
        return new Operator(id, code, name, type, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "");
    }
}
