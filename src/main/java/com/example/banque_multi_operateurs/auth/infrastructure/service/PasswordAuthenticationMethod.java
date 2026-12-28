package com.example.banque_multi_operateurs.auth.infrastructure.service;

import com.example.banque_multi_operateurs.auth.application.ports.out.AuthenticationMethod;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginCommand;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginUseCase;

public class PasswordAuthenticationMethod implements AuthenticationMethod {
    private final LoginUseCase loginUseCase;
    private final String clearPassword;

    public PasswordAuthenticationMethod(LoginUseCase loginUseCase, String clearPassword) {
        this.loginUseCase = loginUseCase;
        this.clearPassword = clearPassword;
    }

    @Override
    public String authenticate(String email) {
        return this.loginUseCase.execute(new LoginCommand(email, this.clearPassword));
    }
}
