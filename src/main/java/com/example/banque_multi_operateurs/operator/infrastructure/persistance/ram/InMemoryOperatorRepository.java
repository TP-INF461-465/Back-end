package com.example.banque_multi_operateurs.operator.infrastructure.persistance.ram;

import com.example.banque_multi_operateurs.core.persistance.ram.InMemoryRepository;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

import java.util.Optional;

public class InMemoryOperatorRepository extends InMemoryRepository<Operator> implements OperatorRepository {

    @Override
    public Optional<Operator> findByCode(String code) {
        return this.entities.values().stream()
                .filter(operator -> operator.getCode().equals(code))
                .findFirst();
    }
}
