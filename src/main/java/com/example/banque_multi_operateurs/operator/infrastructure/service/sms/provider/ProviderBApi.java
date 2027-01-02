package com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Simulated API of provider B: it only understands SOAP (XML). */
public class ProviderBApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProviderBApi.class);

    public String callSoap(String xmlEnvelope) {
        LOGGER.info("Provider B received: {}", xmlEnvelope);
        return "<status>SENT</status>";
    }
}
