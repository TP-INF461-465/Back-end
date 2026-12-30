package com.example.banque_multi_operateurs.auth.infrastructure.http.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** JSON body sent to log in: the credential is a password or a code, depending on the type. */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String type,
        @NotBlank String credential) {
}
