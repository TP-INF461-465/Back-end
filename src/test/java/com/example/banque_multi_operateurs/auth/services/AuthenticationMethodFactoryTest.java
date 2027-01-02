package com.example.banque_multi_operateurs.auth.services;

import com.example.banque_multi_operateurs.auth.application.useCases.LoginUseCase;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpUseCase;
import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.auth.infrastructure.persistance.ram.InMemoryOtpRepository;
import com.example.banque_multi_operateurs.auth.infrastructure.service.AuthConfigurationManager;
import com.example.banque_multi_operateurs.auth.infrastructure.service.AuthenticationMethodFactory;
import com.example.banque_multi_operateurs.auth.infrastructure.service.ConCreteJWTService;
import com.example.banque_multi_operateurs.auth.infrastructure.service.OtpAuthenticationMethod;
import com.example.banque_multi_operateurs.auth.infrastructure.service.PasswordAuthenticationMethod;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import com.example.banque_multi_operateurs.user.infrastructure.service.BcryptPasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationMethodFactoryTest {

    private static final String EMAIL = "marie@example.com";
    private static final String CLEAR_PASSWORD = "Secret123";
    private static final String CODE = "004217";

    private ConCreteJWTService jwtService;
    private AuthenticationMethodFactory factory;

    @BeforeEach
    void setUp() {
        var passwordHasher = new BcryptPasswordHasher();
        jwtService = new ConCreteJWTService(3600L, "test-secret-with-at-least-32-characters");

        var userRepository = new InMemoryUserRepository();
        userRepository.save(new User("1", "Marie", "Dupont", new Email(EMAIL), "+237600000000",
                passwordHasher.hash(CLEAR_PASSWORD), Role.CLIENT));

        var otpRepository = new InMemoryOtpRepository();
        otpRepository.save(new Otp("otp-1", "1", CODE, Instant.now().plusSeconds(60)));

        factory = new AuthenticationMethodFactory(
                new LoginUseCase(userRepository, passwordHasher, jwtService),
                new LoginWithOtpUseCase(userRepository, otpRepository, jwtService));
    }

    @Test
    void shouldCreateMethodMatchingType() {
        assertInstanceOf(PasswordAuthenticationMethod.class,
                factory.create(AuthenticationMethodFactory.PASSWORD, CLEAR_PASSWORD));
        assertInstanceOf(OtpAuthenticationMethod.class,
                factory.create(AuthenticationMethodFactory.OTP, CODE));
    }

    /** The same calling code works with every method: only the type, known at runtime, changes. */
    @Test
    void shouldSwitchMethodAtRuntime() {
        String passwordToken = authenticate(AuthenticationMethodFactory.PASSWORD, CLEAR_PASSWORD);
        String otpToken = authenticate(AuthenticationMethodFactory.OTP, CODE);

        assertEquals("1", jwtService.parse(passwordToken).id());
        assertEquals("1", jwtService.parse(otpToken).id());
    }

    @Test
    void shouldRejectCredentialOfAnotherMethod() {
        assertThrows(IllegalArgumentException.class,
                () -> authenticate(AuthenticationMethodFactory.PASSWORD, CODE));
        assertThrows(IllegalArgumentException.class,
                () -> authenticate(AuthenticationMethodFactory.OTP, CLEAR_PASSWORD));
    }

    @Test
    void shouldUseTheDefaultMethodWithoutType() {
        AuthConfigurationManager configuration = AuthConfigurationManager.getInstance();
        try {
            assertInstanceOf(PasswordAuthenticationMethod.class, factory.create(null, CLEAR_PASSWORD));

            configuration.setDefaultMethod(AuthenticationMethodFactory.OTP);
            assertInstanceOf(OtpAuthenticationMethod.class, factory.create(null, CODE));
        } finally {
            // The instance is shared by all the tests
            configuration.close();
        }
    }

    @Test
    void shouldRejectUnknownType() {
        assertThrows(IllegalArgumentException.class, () -> factory.create("UNKNOWN", CODE));
    }

    private String authenticate(String type, String credential) {
        return factory.create(type, credential).authenticate(EMAIL);
    }
}
