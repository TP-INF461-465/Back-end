package com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsGateway;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

/** Translates an SMS into the JSON of provider A. */
public class ProviderAAdapter implements SmsGateway {

    private final ProviderAApi api;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProviderAAdapter(ProviderAApi api) {
        this.api = api;
    }

    @Override
    public void sendSms(String recipient, String message) {
        String json = this.objectMapper.writeValueAsString(Map.of("to", recipient, "text", message));

        ResponseEntity<String> response = this.api.sendJson(json);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Provider A refused the SMS: " + response.getStatusCode());
        }
    }
}
