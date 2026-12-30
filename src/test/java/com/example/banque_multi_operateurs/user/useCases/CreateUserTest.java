package com.example.banque_multi_operateurs.user.useCases;

import com.example.banque_multi_operateurs.user.application.ports.out.PasswordHasher;
import com.example.banque_multi_operateurs.user.application.useCases.CreateUserCommand;
import com.example.banque_multi_operateurs.user.application.useCases.CreateUserUseCase;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import com.example.banque_multi_operateurs.user.infrastructure.service.BcryptPasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateUserTest {

    private static final String CLEAR_PASSWORD = "Secret123";

    private InMemoryUserRepository userRepository;
    private PasswordHasher passwordHasher;
    private CreateUserUseCase useCase;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        passwordHasher = new BcryptPasswordHasher();
        useCase = new CreateUserUseCase(userRepository, passwordHasher);
    }

    @Test
    void shouldCreateUser() {
        String id = useCase.execute(commandWithEmail("marie@example.com"));

        User user = userRepository.findById(id).orElseThrow();
        assertEquals("Marie", user.getFirstName());
        assertEquals("Dupont", user.getLastName());
        assertEquals(new Email("marie@example.com"), user.getEmail());
        assertEquals("+237600000000", user.getPhoneNumber());
        assertEquals(Role.CLIENT, user.getRole());
    }

    @Test
    void shouldHashPassword() {
        String id = useCase.execute(commandWithEmail("marie@example.com"));

        User user = userRepository.findById(id).orElseThrow();
        assertNotEquals(CLEAR_PASSWORD, user.getPassword());
        assertTrue(passwordHasher.match(CLEAR_PASSWORD, user.getPassword()));
    }

    @Test
    void shouldRejectEmailAlreadyUsed() {
        useCase.execute(commandWithEmail("marie@example.com"));
        CreateUserCommand duplicate = commandWithEmail("MARIE@example.com");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(duplicate));
        assertEquals(1, userRepository.findByRole(Role.CLIENT).size());
    }

    @Test
    void shouldRejectInvalidEmail() {
        CreateUserCommand invalid = commandWithEmail("not-an-email");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(invalid));
        assertTrue(userRepository.findByRole(Role.CLIENT).isEmpty());
    }

    private CreateUserCommand commandWithEmail(String email) {
        return new CreateUserCommand(
                "Marie", "Dupont", email, "+237600000000", CLEAR_PASSWORD, Role.CLIENT);
    }
}
