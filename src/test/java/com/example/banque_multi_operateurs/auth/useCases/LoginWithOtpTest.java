package com.example.banque_multi_operateurs.auth.useCases;

import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpCommand;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpUseCase;
import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.auth.infrastructure.persistance.ram.InMemoryOtpRepository;
import com.example.banque_multi_operateurs.auth.infrastructure.service.ConCreteJWTService;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginWithOtpTest {

    private static final String EMAIL = "marie@example.com";
    private static final String CODE = "004217";

    private InMemoryOtpRepository otpRepository;
    private ConCreteJWTService jwtService;
    private LoginWithOtpUseCase useCase;

    @BeforeEach
    void setUp() {
        var userRepository = new InMemoryUserRepository();
        userRepository.save(new User("1", "Marie", "Dupont", new Email(EMAIL), "+237600000000",
                "hash", Role.CLIENT));

        otpRepository = new InMemoryOtpRepository();
        jwtService = new ConCreteJWTService(3600L, "test-secret-with-at-least-32-characters");
        useCase = new LoginWithOtpUseCase(userRepository, otpRepository, jwtService);
    }

    @Test
    void shouldReturnTokenOfUser() {
        saveOtp(Instant.now().plusSeconds(60));

        String token = useCase.execute(new LoginWithOtpCommand(EMAIL, CODE));

        assertEquals("1", jwtService.parse(token).id());
    }

    @Test
    void shouldRejectWrongCode() {
        saveOtp(Instant.now().plusSeconds(60));

        assertRejected("999999");
    }

    @Test
    void shouldRejectExpiredCode() {
        saveOtp(Instant.now().minusSeconds(1));

        assertRejected(CODE);
    }

    @Test
    void shouldRejectCodeAlreadyUsed() {
        saveOtp(Instant.now().plusSeconds(60));
        useCase.execute(new LoginWithOtpCommand(EMAIL, CODE));

        assertRejected(CODE);
    }

    private void saveOtp(Instant expiresAt) {
        otpRepository.save(new Otp("otp-1", "1", CODE, expiresAt));
    }

    private void assertRejected(String code) {
        var command = new LoginWithOtpCommand(EMAIL, code);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }
}
