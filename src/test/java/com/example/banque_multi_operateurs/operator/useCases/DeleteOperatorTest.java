package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.operator.application.useCases.DeleteOperatorCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.DeleteOperatorUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteOperatorTest {

    private InMemoryOperatorRepository operatorRepository;
    private DeleteOperatorUseCase useCase;

    @BeforeEach
    void setUp() {
        operatorRepository = new InMemoryOperatorRepository();
        useCase = new DeleteOperatorUseCase(operatorRepository);
        operatorRepository.save(new Operator("1", "BANK_A", "Bank A", OperatorType.BANK, "admin-1"));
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
}
