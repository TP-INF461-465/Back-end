package com.example.banque_multi_operateurs.operator.infrastructure.spring;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.sql.SQLOperatorRepository;
import com.example.banque_multi_operateurs.operator.infrastructure.service.ConcreteOperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.ConsoleSmsService;

import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.SmsNotificationService;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OperatorConfiguration {

    @Bean
    OperatorRepository operatorRepository(EntityManager entityManager) {
        return new SQLOperatorRepository(entityManager);
    }

    @Bean
    OperatorFactoryProvider operatorFactoryProvider(SmsService smsService) {
        return new ConcreteOperatorFactoryProvider(smsService);
    }

    /** Spring calls close() by itself when the application stops. */
    @Bean
    SmsService smsService(@Value("${twilio.account-sid:}") String accountSid,
                          @Value("${twilio.auth-token:}") String authToken,
                          @Value("${twilio.phone-number:}") String phoneNumber) {
        if (accountSid.isBlank() || authToken.isBlank() || phoneNumber.isBlank()) {
            return new ConsoleSmsService();
        }

        SmsNotificationService service = SmsNotificationService.getInstance();
        service.open(accountSid, authToken, phoneNumber);
        return service;
    }
}
