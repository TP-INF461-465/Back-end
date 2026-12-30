package com.example.banque_multi_operateurs.auth.infrastructure.service;

import com.example.banque_multi_operateurs.auth.application.ports.out.AuthenticationMethod;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpCommand;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpUseCase;

public class OtpAuthenticationMethod implements AuthenticationMethod {
    private final LoginWithOtpUseCase loginWithOtpUseCase;
    private final String code;

    public OtpAuthenticationMethod(LoginWithOtpUseCase loginWithOtpUseCase, String code) {
        this.loginWithOtpUseCase = loginWithOtpUseCase;
        this.code = code;
    }

    @Override
    public String authenticate(String email) {
        return this.loginWithOtpUseCase.execute(new LoginWithOtpCommand(email, this.code));
    }
}
