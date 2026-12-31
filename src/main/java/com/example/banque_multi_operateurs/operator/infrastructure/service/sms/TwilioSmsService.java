package com.example.banque_multi_operateurs.operator.infrastructure.service.sms;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class TwilioSmsService implements SmsService {

    private final TwilioRestClient client;
    private final String phoneNumber;

    public TwilioSmsService(TwilioRestClient client, String phoneNumber) {
        this.client = client;
        this.phoneNumber = phoneNumber;
    }

    /** The SMS comes from the Twilio number, so the sender is written in the text. */
    @Override
    public void sendSms(String sender, String recipient, String message) {
        Message.creator(
                new PhoneNumber(recipient),
                new PhoneNumber(this.phoneNumber),
                sender + ": " + message
        ).create(this.client);
    }
}
