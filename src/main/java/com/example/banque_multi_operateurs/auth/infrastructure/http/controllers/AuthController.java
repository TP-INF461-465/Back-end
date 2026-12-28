package com.example.banque_multi_operateurs.auth.infrastructure.http.controllers;

import com.example.banque_multi_operateurs.auth.application.useCases.CreateOtpUseCase;
import com.example.banque_multi_operateurs.auth.infrastructure.http.requests.CreateOtpRequest;
import com.example.banque_multi_operateurs.auth.infrastructure.http.requests.LoginRequest;
import com.example.banque_multi_operateurs.auth.infrastructure.service.AuthenticationMethodFactory;
import com.example.banque_multi_operateurs.core.http.responses.SuccessResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final CreateOtpUseCase createOtpUseCase;
    private final AuthenticationMethodFactory authenticationMethodFactory;

    public AuthController(CreateOtpUseCase createOtpUseCase, AuthenticationMethodFactory authenticationMethodFactory) {
        this.createOtpUseCase = createOtpUseCase;
        this.authenticationMethodFactory = authenticationMethodFactory;
    }

    /** The code is never in the response: anyone could log in with only an email. */
    @PostMapping("/otp")
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<Void> createOtp(@Valid @RequestBody CreateOtpRequest request) {
        // send the returned code by SMS
        createOtpUseCase.execute(request.toCommand());
        return new SuccessResponse<>("Code created", HttpStatus.CREATED.value(), null);
    }

    @PostMapping("/login")
    public SuccessResponse<String> login(@Valid @RequestBody LoginRequest request) {
        var method = authenticationMethodFactory.create(request.type(), request.credential());
        String token = method.authenticate(request.email());
        return new SuccessResponse<>("User authenticated", HttpStatus.OK.value(), token);
    }
}
