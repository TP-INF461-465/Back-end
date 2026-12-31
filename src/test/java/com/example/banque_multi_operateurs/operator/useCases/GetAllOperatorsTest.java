package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.core.application.ports.in.PageResult;
import com.example.banque_multi_operateurs.operator.application.useCases.GetAllOperatorsCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetAllOperatorsUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetAllOperatorsTest {

    private GetAllOperatorsUseCase useCase;

    @BeforeEach
    void setUp() {
        InMemoryOperatorRepository operatorRepository = new InMemoryOperatorRepository();
        useCase = new GetAllOperatorsUseCase(operatorRepository);
        operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));
        operatorRepository.save(operator("2", "MOBILE_B", "Mobile B", OperatorType.MOBILE_MONEY));
        operatorRepository.save(operator("3", "BANK_C", "Bank C", OperatorType.BANK));
    }

    @Test
    void shouldReturnOperatorsPageByPage() {
        PageResult<Operator> first = useCase.execute(new GetAllOperatorsCommand(0, 2));
        PageResult<Operator> second = useCase.execute(new GetAllOperatorsCommand(1, 2));

        assertEquals(2, first.items().size());
        assertEquals(1, second.items().size());
        assertEquals("BANK_C", second.items().getFirst().getCode());
        assertEquals(3, second.total());
    }

    @Test
    void shouldRejectInvalidPageOrSize() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(new GetAllOperatorsCommand(-1, 10)));
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(new GetAllOperatorsCommand(0, 0)));
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(new GetAllOperatorsCommand(0, 101)));
    }

    private Operator operator(String id, String code, String name, OperatorType type) {
        return new Operator(id, code, name, type, "admin-1",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "");
    }
}
