package com.example.banque_multi_operateurs.user.infrastructure.http.requests;

import com.example.banque_multi_operateurs.user.application.useCases.UpdateUserCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** JSON body sent to update a user. */
public record UpdateUserRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "\\+[1-9][0-9]{7,14}", message = "must look like +237600000000")
        String phoneNumber) {

    /** The id comes from the URL. */
    public UpdateUserCommand toCommand(String id) {
        return new UpdateUserCommand(id, firstName, lastName, email, phoneNumber);
    }
}
