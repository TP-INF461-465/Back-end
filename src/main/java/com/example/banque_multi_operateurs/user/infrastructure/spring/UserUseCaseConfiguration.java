package com.example.banque_multi_operateurs.user.infrastructure.spring;

import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.application.ports.out.PasswordHasher;
import com.example.banque_multi_operateurs.user.application.useCases.CreateUserUseCase;
import com.example.banque_multi_operateurs.user.application.useCases.GetUserByIdUseCase;
import com.example.banque_multi_operateurs.user.application.useCases.UpdateUserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserUseCaseConfiguration {

    @Bean
    CreateUserUseCase createUserUseCase(UserRepository userRepository, PasswordHasher passwordHasher) {
        return new CreateUserUseCase(userRepository, passwordHasher);
    }

    @Bean
    GetUserByIdUseCase getUserByIdUseCase(UserRepository userRepository) {
        return new GetUserByIdUseCase(userRepository);
    }

    @Bean
    UpdateUserUseCase updateUserUseCase(UserRepository userRepository) {
        return new UpdateUserUseCase(userRepository);
    }
}
