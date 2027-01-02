package com.example.banque_multi_operateurs.operator.infrastructure.spring;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsGateway;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.operator.infrastructure.persistance.sql.SQLOperatorRepository;
import com.example.banque_multi_operateurs.operator.infrastructure.service.ConcreteOperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.ConsoleSmsService;

import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.SmsNotificationService;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.TwilioSmsService;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderAAdapter;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderAApi;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderBAdapter;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderBApi;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderCAdapter;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderCApi;
import com.twilio.http.TwilioRestClient;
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

    /** The provider is chosen with sms.provider. Spring calls close() by itself when the application stops. */
    @Bean
    SmsService smsService(@Value("${sms.provider:TWILIO}") String provider,
                          @Value("${twilio.account-sid:}") String accountSid,
                          @Value("${twilio.auth-token:}") String authToken,
                          @Value("${twilio.phone-number:}") String phoneNumber) {
        boolean noKeys = accountSid.isBlank() || authToken.isBlank() || phoneNumber.isBlank();
        if (provider.equals("TWILIO") && noKeys) {
            return new ConsoleSmsService();
        }

        SmsGateway gateway = switch (provider) {
            case "A" -> new ProviderAAdapter(new ProviderAApi());
            case "B" -> new ProviderBAdapter(new ProviderBApi());
            case "C" -> new ProviderCAdapter(new ProviderCApi());
            case "TWILIO" -> new TwilioSmsService(
                    new TwilioRestClient.Builder(accountSid, authToken).build(), phoneNumber);
            default -> throw new IllegalArgumentException("Unknown SMS provider: " + provider);
        };

        SmsNotificationService service = SmsNotificationService.getInstance();
        service.open(gateway);
        return service;
    }
}
