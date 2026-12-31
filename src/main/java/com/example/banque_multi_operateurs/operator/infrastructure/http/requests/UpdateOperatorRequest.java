package com.example.banque_multi_operateurs.operator.infrastructure.http.requests;

import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorCommand;
import jakarta.validation.constraints.NotBlank;

/** JSON body sent to update an operator. */
public record UpdateOperatorRequest(@NotBlank String name) {

    /** The id comes from the URL. */
    public UpdateOperatorCommand toCommand(String id) {
        return new UpdateOperatorCommand(id, name);
    }
}
