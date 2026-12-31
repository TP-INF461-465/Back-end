package com.example.banque_multi_operateurs.operator.infrastructure.service.sms;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Used when there are no Twilio keys: the SMS is only written in the console. */
public class ConsoleSmsService implements SmsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsoleSmsService.class);

    @Override
    public void sendSms(String sender, String recipient, String message) {
        LOGGER.info("SMS to {}: {}: {}", recipient, sender, message);
    }
}
