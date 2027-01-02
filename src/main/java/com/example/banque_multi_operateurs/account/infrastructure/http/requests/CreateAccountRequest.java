package com.example.banque_multi_operateurs.account.infrastructure.http.requests;

import com.example.banque_multi_operateurs.account.application.useCases.CreateAccountCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** JSON body sent to create an account. */
public record CreateAccountRequest(
        /* The format depends on the operator: it is checked by the use case. */
        @NotBlank String number,
        @NotBlank String operatorId,
        @NotBlank @Pattern(regexp = "[A-Z]{3}", message = "must look like XAF")
        String currency) {

    /** userId is the id of the logged-in user: it never comes from the body. */
    public CreateAccountCommand toCommand(String userId) {
        return new CreateAccountCommand(number, userId, operatorId, currency);
    }
}
