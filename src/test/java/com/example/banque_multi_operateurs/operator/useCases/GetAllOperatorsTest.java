package com.example.banque_multi_operateurs.operator.useCases;

import com.example.banque_multi_operateurs.core.application.ports.in.PageResult;
import com.example.banque_multi_operateurs.operator.application.useCases.GetAllOperatorsCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetAllOperatorsUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram.InMemoryOperatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetAllOperatorsTest {

    private GetAllOperatorsUseCase useCase;

    @BeforeEach
    void setUp() {
        InMemoryOperatorRepository operatorRepository = new InMemoryOperatorRepository();
        useCase = new GetAllOperatorsUseCase(operatorRepository);
        operatorRepository.save(new Operator("1", "BANK_A", "Bank A", OperatorType.BANK, "admin-1"));
        operatorRepository.save(new Operator("2", "MOBILE_B", "Mobile B", OperatorType.MOBILE_MONEY, "admin-1"));
        operatorRepository.save(new Operator("3", "BANK_C", "Bank C", OperatorType.BANK, "admin-1"));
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
}
