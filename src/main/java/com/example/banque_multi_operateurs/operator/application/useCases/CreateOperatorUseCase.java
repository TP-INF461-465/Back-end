package com.example.banque_multi_operateurs.operator.application.useCases;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

import java.util.UUID;

public class CreateOperatorUseCase {

    private final OperatorRepository operatorRepository;

    public CreateOperatorUseCase(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    /** Creates the operator and returns its id. */
    public String execute(CreateOperatorCommand command) {
        if (operatorRepository.findByCode(command.code()).isPresent()) {
            throw new IllegalArgumentException("Operator code already used: " + command.code());
        }

        Operator operator = new Operator(
                UUID.randomUUID().toString(),
                command.code(),
                command.name(),
                command.type(),
                command.createdBy(),
                command.maxAmount(),
                command.depositRate(),
                command.withdrawalRate(),
                command.transferRate(),
                command.accountPrefix());

        return operatorRepository.save(operator).getId();
    }
}
