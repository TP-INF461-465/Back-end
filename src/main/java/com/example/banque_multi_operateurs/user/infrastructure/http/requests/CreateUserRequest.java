package com.example.banque_multi_operateurs.user.infrastructure.http.requests;

import com.example.banque_multi_operateurs.user.application.useCases.CreateUserCommand;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** JSON body sent to create a user. */
public record CreateUserRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "\\+[1-9][0-9]{7,14}", message = "must look like +237600000000")
        String phoneNumber,
        /* BCrypt does not accept more than 72 bytes. */
        @NotBlank @Size(min = 8, max = 72) String password) {

    /** The role is chosen by the server: a caller must not be able to make itself ADMIN. */
    public CreateUserCommand toCommand(Role role) {
        return new CreateUserCommand(firstName, lastName, email, phoneNumber, password, role);
    }
}
