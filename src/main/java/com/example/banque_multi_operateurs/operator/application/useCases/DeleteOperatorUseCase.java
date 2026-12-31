package com.example.banque_multi_operateurs.operator.application.useCases;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;

public class DeleteOperatorUseCase {

    private final OperatorRepository operatorRepository;

    public DeleteOperatorUseCase(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    public void execute(DeleteOperatorCommand command) {
        if (operatorRepository.findById(command.id()).isEmpty()) {
            throw new IllegalArgumentException("Operator not found: " + command.id());
        }

        operatorRepository.deleteById(command.id());
    }
}
