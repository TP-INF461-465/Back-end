package com.example.banque_multi_operateurs.auth.infrastructure.spring;

import com.example.banque_multi_operateurs.auth.application.ports.in.OtpRepository;
import com.example.banque_multi_operateurs.auth.application.ports.out.AuthContext;
import com.example.banque_multi_operateurs.auth.application.ports.out.JWTService;
import com.example.banque_multi_operateurs.auth.application.ports.out.TokenBlacklist;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginUseCase;
import com.example.banque_multi_operateurs.auth.application.useCases.LoginWithOtpUseCase;
import com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql.SQLOtpRepository;
import com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql.SQLTokenBlacklist;
import com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql.SQLTokenBlacklistAccessor;
import com.example.banque_multi_operateurs.auth.infrastructure.service.AuthConfigurationManager;
import com.example.banque_multi_operateurs.auth.infrastructure.service.AuthenticationMethodFactory;
import com.example.banque_multi_operateurs.auth.infrastructure.service.ConCreteJWTService;
import com.example.banque_multi_operateurs.auth.infrastructure.service.SpringSecurityAuthContext;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthConfiguration {

    @Bean
    JWTService jwtService(
            @Value("${auth.jwt.expiration}") Long expiration,
            @Value("${auth.jwt.secret}") String secret
    ) {
        return new ConCreteJWTService(expiration, secret);
    }

    @Bean
    TokenBlacklist tokenBlacklist(SQLTokenBlacklistAccessor accessor) {
        return new SQLTokenBlacklist(accessor);
    }

    @Bean
    AuthContext authContext() {
        return new SpringSecurityAuthContext();
    }

    @Bean
    OtpRepository otpRepository(EntityManager entityManager) {
        return new SQLOtpRepository(entityManager);
    }

    /** Spring calls close() by itself when the application stops. */
    @Bean
    AuthConfigurationManager authConfigurationManager() {
        return AuthConfigurationManager.getInstance();
    }

    @Bean
    AuthenticationMethodFactory authenticationMethodFactory(LoginUseCase loginUseCase, LoginWithOtpUseCase loginWithOtpUseCase) {
        return new AuthenticationMethodFactory(loginUseCase, loginWithOtpUseCase);
    }
}
