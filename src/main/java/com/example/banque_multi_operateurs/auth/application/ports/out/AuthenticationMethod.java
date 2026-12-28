package com.example.banque_multi_operateurs.auth.application.ports.out;

public interface AuthenticationMethod {
    /** Returns the token of the user, or throws IllegalArgumentException when refused. */
    String authenticate(String email);
}
