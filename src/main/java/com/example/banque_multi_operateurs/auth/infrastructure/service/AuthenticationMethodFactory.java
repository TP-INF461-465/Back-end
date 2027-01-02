package com.example.banque_multi_operateurs.auth.infrastructure.service;

import com.example.banque_multi_operateurs.auth.application.ports.out.AuthenticationMethod;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginUseCase;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpUseCase;

public class AuthenticationMethodFactory {
    public static final String PASSWORD = "PASSWORD";
    public static final String OTP = "OTP";

    private final LoginUseCase loginUseCase;
    private final LoginWithOtpUseCase loginWithOtpUseCase;

    public AuthenticationMethodFactory(LoginUseCase loginUseCase, LoginWithOtpUseCase loginWithOtpUseCase) {
        this.loginUseCase = loginUseCase;
        this.loginWithOtpUseCase = loginWithOtpUseCase;
    }

    public AuthenticationMethod create(String type, String credential) {
        if (type == null) {
            type = AuthConfigurationManager.getInstance().getDefaultMethod();
        }
        return switch (type) {
            case PASSWORD -> new PasswordAuthenticationMethod(this.loginUseCase, credential);
            case OTP -> new OtpAuthenticationMethod(this.loginWithOtpUseCase, credential);
            default -> throw new IllegalArgumentException("Unknown authentication method: " + type);
        };
    }
}
