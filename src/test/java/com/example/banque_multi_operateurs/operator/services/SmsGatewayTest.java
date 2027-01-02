package com.example.banque_multi_operateurs.operator.services;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsGateway;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderAAdapter;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderAApi;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderBAdapter;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderBApi;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderCAdapter;
import com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider.ProviderCApi;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The same call, translated into the format of each provider. */
class SmsGatewayTest {

    private static final String RECIPIENT = "+237600000000";
    private static final String MESSAGE = "Reçu: 5 < 10 & \"ok\"";

    private final List<String> received = new ArrayList<>();

    @Test
    void shouldSendJsonToProviderA() {
        SmsGateway gateway = new ProviderAAdapter(new ProviderAApi() {
            @Override
            public ResponseEntity<String> sendJson(String jsonBody) {
                received.add(jsonBody);
                return super.sendJson(jsonBody);
            }
        });

        gateway.sendSms(RECIPIENT, MESSAGE);

        assertEquals(Map.of("to", RECIPIENT, "text", MESSAGE),
                new ObjectMapper().readValue(received.getFirst(), Map.class));
    }

    @Test
    void shouldSendSoapToProviderB() {
        SmsGateway gateway = new ProviderBAdapter(new ProviderBApi() {
            @Override
            public String callSoap(String xmlEnvelope) {
                received.add(xmlEnvelope);
                return super.callSoap(xmlEnvelope);
            }
        });

        gateway.sendSms(RECIPIENT, MESSAGE);

        assertTrue(received.getFirst().contains("<Recipient>+237600000000</Recipient>"));
        assertTrue(received.getFirst().contains("<Message>Reçu: 5 &lt; 10 &amp; &quot;ok&quot;</Message>"));
    }

    @Test
    void shouldCallTheUrlOfProviderC() {
        SmsGateway gateway = new ProviderCAdapter(new ProviderCApi() {
            @Override
            public int callUrl(String url) {
                received.add(url);
                return super.callUrl(url);
            }
        });

        gateway.sendSms(RECIPIENT, MESSAGE);

        assertEquals("https://sms.provider-c.example/send?to=%2B237600000000"
                + "&msg=Re%C3%A7u%3A+5+%3C+10+%26+%22ok%22", received.getFirst());
    }

    @Test
    void shouldFailWhenTheProviderRefuses() {
        SmsGateway gateway = new ProviderCAdapter(new ProviderCApi() {
            @Override
            public int callUrl(String url) {
                return 500;
            }
        });

        assertThrows(IllegalStateException.class, () -> gateway.sendSms(RECIPIENT, MESSAGE));
    }
}
