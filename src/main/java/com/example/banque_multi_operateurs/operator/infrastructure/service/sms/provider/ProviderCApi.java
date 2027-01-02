package com.example.banque_multi_operateurs.operator.infrastructure.service.sms.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Simulated API of provider C: everything is in the URL. */
public class ProviderCApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProviderCApi.class);

    /** Returns the HTTP code of the response. */
    public int callUrl(String url) {
        LOGGER.info("Provider C received: {}", url);
        return 200;
    }
}
