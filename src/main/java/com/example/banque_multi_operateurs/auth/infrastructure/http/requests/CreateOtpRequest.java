package com.example.banque_multi_operateurs.auth.infrastructure.http.requests;

import com.example.banque_multi_operateurs.auth.application.useCases.CreateOtpCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** JSON body sent to ask for a code. */
public record CreateOtpRequest(
        @NotBlank @Email String email) {

    public CreateOtpCommand toCommand() {
        return new CreateOtpCommand(email);
    }
}
