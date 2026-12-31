package com.example.banque_multi_operateurs.operator.infrastructure.http.requests;

import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorCommand;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** JSON body sent to create an operator. */
public record CreateOperatorRequest(
        @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]*", message = "must look like BANK_A")
        String code,
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "BANK|MOBILE_MONEY", message = "must be BANK or MOBILE_MONEY")
        String type) {

    /** createdBy is the id of the logged-in user: it never comes from the body. */
    public CreateOperatorCommand toCommand(String createdBy) {
        return new CreateOperatorCommand(code, name, OperatorType.valueOf(type), createdBy);
    }
}
