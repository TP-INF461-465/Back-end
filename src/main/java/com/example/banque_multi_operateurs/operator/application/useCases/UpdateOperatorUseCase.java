package com.example.banque_multi_operateurs.operator.application.useCases;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

public class UpdateOperatorUseCase {

    private final OperatorRepository operatorRepository;

    public UpdateOperatorUseCase(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    public void execute(UpdateOperatorCommand command) {
        Operator operator = operatorRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Operator not found: " + command.id()));

        operator.setName(command.name());

        operatorRepository.update(operator);
    }
}
