package com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsGateway;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Translates an SMS into the URL of provider C. */
public class ProviderCAdapter implements SmsGateway {

    private final ProviderCApi api;

    public ProviderCAdapter(ProviderCApi api) {
        this.api = api;
    }

    @Override
    public void sendSms(String recipient, String message) {
        String url = "https://sms.provider-c.example/send?to=" + encode(recipient) + "&msg=" + encode(message);

        int httpCode = this.api.callUrl(url);

        if (httpCode != 200) {
            throw new IllegalStateException("Provider C refused the SMS: " + httpCode);
        }
    }

    /** Spaces, accents and + are not allowed as they are in a URL. */
    private String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }
}
