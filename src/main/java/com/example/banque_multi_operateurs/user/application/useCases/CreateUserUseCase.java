package com.example.banque_multi_operateurs.user.application.useCases;

import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.application.ports.out.PasswordHasher;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

import java.util.UUID;

public class CreateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public CreateUserUseCase(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    /** Creates the user and returns its id. */
    public String execute(CreateUserCommand command) {
        Email email = new Email(command.email());

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already used: " + email);
        }

        User user = new User(
                UUID.randomUUID().toString(),
                command.firstName(),
                command.lastName(),
                email,
                command.phoneNumber(),
                passwordHasher.hash(command.clearPassword()),
                command.role());

        return userRepository.save(user).getId();
    }
}
