package com.example.banque_multi_operateurs.operator.infrastructure.service.sms;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsGateway;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

/** Adapter of the real Twilio API. */
public class TwilioSmsService implements SmsGateway {

    private final TwilioRestClient client;
    private final String phoneNumber;

    public TwilioSmsService(TwilioRestClient client, String phoneNumber) {
        this.client = client;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void sendSms(String recipient, String message) {
        Message.creator(
                new PhoneNumber(recipient),
                new PhoneNumber(this.phoneNumber),
                message
        ).create(this.client);
    }
}
