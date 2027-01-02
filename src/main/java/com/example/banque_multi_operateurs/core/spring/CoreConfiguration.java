package com.example.banque_multi_operateurs.core.spring;

import com.example.banque_multi_operateurs.core.service.EventManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CoreConfiguration {

    /** Spring calls close() by itself when the application stops. */
    @Bean
    EventManager eventManager() {
        return EventManager.getInstance();
    }
}
