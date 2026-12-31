package com.example.banque_multi_operateurs.operator.infrastructure.spring;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.sql.SQLOperatorRepository;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OperatorConfiguration {

    @Bean
    OperatorRepository operatorRepository(EntityManager entityManager) {
        return new SQLOperatorRepository(entityManager);
    }
}
