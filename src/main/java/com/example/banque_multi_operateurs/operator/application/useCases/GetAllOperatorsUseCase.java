package com.example.banque_multi_operateurs.operator.application.useCases;

import com.example.banque_multi_operateurs.core.application.ports.in.PageResult;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

public class GetAllOperatorsUseCase {

    private static final int MAX_SIZE = 100;

    private final OperatorRepository operatorRepository;

    public GetAllOperatorsUseCase(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    public PageResult<Operator> execute(GetAllOperatorsCommand command) {
        if (command.page() < 0) {
            throw new IllegalArgumentException("Page must not be negative");
        }
        if (command.size() < 1 || command.size() > MAX_SIZE) {
            throw new IllegalArgumentException("Size must be between 1 and " + MAX_SIZE);
        }

        return operatorRepository.findAll(command.page(), command.size());
    }
}
