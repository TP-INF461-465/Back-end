package com.example.banque_multi_operateurs.auth.useCases;

import com.example.banque_multi_operateurs.auth.application.useCases.LoginCommand;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginUseCase;
import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;
import com.example.banque_multi_operateurs.auth.infrastructure.service.ConCreteJWTService;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import com.example.banque_multi_operateurs.user.infrastructure.service.BcryptPasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginTest {

    private static final String EMAIL = "marie@example.com";
    private static final String CLEAR_PASSWORD = "Secret123";

    private ConCreteJWTService jwtService;
    private LoginUseCase useCase;

    @BeforeEach
    void setUp() {
        var userRepository = new InMemoryUserRepository();
        var passwordHasher = new BcryptPasswordHasher();
        jwtService = new ConCreteJWTService(3600L, "test-secret-with-at-least-32-characters");
        useCase = new LoginUseCase(userRepository, passwordHasher, jwtService);

        userRepository.save(new User("1", "Marie", "Dupont", new Email(EMAIL), "+237600000000",
                passwordHasher.hash(CLEAR_PASSWORD), Role.CLIENT));
    }

    @Test
    void shouldReturnTokenOfUser() {
        String token = useCase.execute(new LoginCommand(EMAIL, CLEAR_PASSWORD));

        AuthUser authUser = jwtService.parse(token);
        assertEquals("1", authUser.id());
        assertEquals(new Email(EMAIL), authUser.email());
        assertEquals(Role.CLIENT, authUser.role());
    }

    @Test
    void shouldRejectWrongPassword() {
        var command = new LoginCommand(EMAIL, "wrong-password");

        var exception = assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
        assertEquals("Invalid email or password", exception.getMessage());
    }

    @Test
    void shouldRejectUnknownEmail() {
        var command = new LoginCommand("unknown@example.com", CLEAR_PASSWORD);

        var exception = assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
        assertEquals("Invalid email or password", exception.getMessage());
    }
}
