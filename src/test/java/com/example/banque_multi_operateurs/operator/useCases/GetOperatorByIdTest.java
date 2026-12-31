package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetOperatorByIdTest {

    private InMemoryOperatorRepository operatorRepository;
    private GetOperatorByIdUseCase useCase;

    @BeforeEach
    void setUp() {
        operatorRepository = new InMemoryOperatorRepository();
        useCase = new GetOperatorByIdUseCase(operatorRepository);
        operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));
    }

    @Test
    void shouldReturnOperator() {
        Operator operator = useCase.execute(new GetOperatorByIdCommand("1"));

        assertEquals("1", operator.getId());
        assertEquals("BANK_A", operator.getCode());
    }

    @Test
    void shouldRejectUnknownOperator() {
        GetOperatorByIdCommand command = new GetOperatorByIdCommand("unknown");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }

    private Operator operator(String id, String code, String name, OperatorType type) {
        return new Operator(id, code, name, type, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "");
    }
}
