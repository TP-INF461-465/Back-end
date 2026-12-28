package com.example.banque_multi_operateurs.user.application.useCases;

import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

public class UpdateUserUseCase {

    private final UserRepository userRepository;

    public UpdateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void execute(UpdateUserCommand command) {
        User user = userRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + command.id()));

        Email email = new Email(command.email());
        // The user may keep its own email
        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already used: " + email);
        }

        user.setFirstName(command.firstName());
        user.setLastName(command.lastName());
        user.setEmail(email);
        user.setPhoneNumber(command.phoneNumber());

        userRepository.update(user);
    }
}
