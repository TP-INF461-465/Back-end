package com.example.banque_multi_operateurs.user.application.useCases;

import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.domaine.model.User;

public class GetUserByIdUseCase {

    private final UserRepository userRepository;

    public GetUserByIdUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User execute(GetUserByIdCommand command) {
        return userRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + command.id()));
    }
}
