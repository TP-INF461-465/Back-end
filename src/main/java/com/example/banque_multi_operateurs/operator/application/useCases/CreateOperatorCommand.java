package com.example.banque_multi_operateurs.operator.application.useCases;

import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;

public record CreateOperatorCommand(
        String code,
        String name,
        OperatorType type,
        String createdBy) {
}
