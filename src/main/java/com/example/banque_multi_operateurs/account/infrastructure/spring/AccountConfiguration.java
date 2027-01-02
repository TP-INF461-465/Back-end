package com.example.banque_multi_operateurs.account.infrastructure.spring;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.infrastructure.persistance.sql.SQLAccountRepository;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountConfiguration {

    @Bean
    AccountRepository accountRepository(EntityManager entityManager) {
        return new SQLAccountRepository(entityManager);
    }
}
