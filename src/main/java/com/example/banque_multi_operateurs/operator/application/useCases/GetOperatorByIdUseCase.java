package com.example.banque_multi_operateurs.operator.application.useCases;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

public class GetOperatorByIdUseCase {

    private final OperatorRepository operatorRepository;

    public GetOperatorByIdUseCase(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    public Operator execute(GetOperatorByIdCommand command) {
        return operatorRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Operator not found: " + command.id()));
    }
}
