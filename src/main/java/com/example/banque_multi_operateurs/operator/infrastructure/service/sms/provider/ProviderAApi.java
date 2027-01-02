package com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;

/** Simulated API of provider A: it only understands JSON. */
public class ProviderAApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProviderAApi.class);

    public ResponseEntity<String> sendJson(String jsonBody) {
        LOGGER.info("Provider A received: {}", jsonBody);
        return ResponseEntity.ok("{\"status\":\"sent\"}");
    }
}
