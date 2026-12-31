package com.example.banque_multi_operateurs.operator.application.ports.in;

import com.example.banque_multi_operateurs.core.application.ports.in.GenericRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

import java.util.Optional;

public interface OperatorRepository extends GenericRepository<Operator> {

    Optional<Operator> findByCode(String code);
}
