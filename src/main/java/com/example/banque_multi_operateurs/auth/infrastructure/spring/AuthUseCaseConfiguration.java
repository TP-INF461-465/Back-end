package com.example.banque_multi_operateurs.auth.infrastructure.spring;

import com.example.banque_multi_operateurs.auth.application.ports.in.OtpRepository;
import com.example.banque_multi_operateurs.auth.application.ports.out.JWTService;
import com.example.banque_multi_operateurs.auth.application.useCases.CreateOtpUseCase;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginUseCase;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpUseCase;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.application.ports.out.PasswordHasher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthUseCaseConfiguration {

    @Bean
    LoginUseCase loginUseCase(UserRepository userRepository, PasswordHasher passwordHasher, JWTService jwtService) {
        return new LoginUseCase(userRepository, passwordHasher, jwtService);
    }

    @Bean
    CreateOtpUseCase createOtpUseCase(UserRepository userRepository, OtpRepository otpRepository) {
        return new CreateOtpUseCase(userRepository, otpRepository);
    }

    @Bean
    LoginWithOtpUseCase loginWithOtpUseCase(UserRepository userRepository, OtpRepository otpRepository, JWTService jwtService) {
        return new LoginWithOtpUseCase(userRepository, otpRepository, jwtService);
    }
}
