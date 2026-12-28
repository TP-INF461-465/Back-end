package com.example.banque_multi_operateurs.user.infrastructure.spring;

import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.application.ports.out.PasswordHasher;
import com.example.banque_multi_operateurs.user.infrastructure.service.BcryptPasswordHasher;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.sql.SQLUserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfiguration {

    @Bean
    PasswordHasher passwordHasher() {
        return new BcryptPasswordHasher();
    }

    @Bean
    UserRepository userRepository(EntityManager entityManager) {
        return new SQLUserRepository(entityManager);
    }
}
