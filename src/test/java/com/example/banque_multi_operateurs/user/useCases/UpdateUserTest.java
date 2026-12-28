package com.example.banque_multi_operateurs.user.useCases;

import com.example.banque_multi_operateurs.user.application.useCases.UpdateUserCommand;
import com.example.banque_multi_operateurs.user.application.useCases.UpdateUserUseCase;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UpdateUserTest {

    private InMemoryUserRepository userRepository;
    private UpdateUserUseCase useCase;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        useCase = new UpdateUserUseCase(userRepository);
        userRepository.save(user("1", "marie@example.com"));
    }

    @Test
    void shouldUpdateUser() {
        useCase.execute(new UpdateUserCommand("1", "Anne", "Martin", "anne@example.com", "+237611111111"));

        User user = userRepository.findById("1").orElseThrow();
        assertEquals("Anne", user.getFirstName());
        assertEquals("Martin", user.getLastName());
        assertEquals(new Email("anne@example.com"), user.getEmail());
        assertEquals("+237611111111", user.getPhoneNumber());
        assertEquals("hash", user.getPassword());
        assertEquals(Role.CLIENT, user.getRole());
    }

    @Test
    void shouldAllowKeepingTheSameEmail() {
        useCase.execute(new UpdateUserCommand("1", "Anne", "Dupont", "marie@example.com", "+237600000000"));

        assertEquals("Anne", userRepository.findById("1").orElseThrow().getFirstName());
    }

    @Test
    void shouldRejectEmailOfAnotherUser() {
        userRepository.save(user("2", "paul@example.com"));
        var command = new UpdateUserCommand("1", "Anne", "Dupont", "paul@example.com", "+237600000000");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
        assertEquals("Marie", userRepository.findById("1").orElseThrow().getFirstName());
    }

    @Test
    void shouldRejectUnknownUser() {
        var command = new UpdateUserCommand("unknown", "Anne", "Dupont", "anne@example.com", "+237600000000");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }

    private User user(String id, String email) {
        return new User(id, "Marie", "Dupont", new Email(email), "+237600000000", "hash", Role.CLIENT);
    }
}
