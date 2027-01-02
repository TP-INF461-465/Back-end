package com.example.banque_multi_operateurs.operator.infrastructure.service.sms;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

/** Singleton: the whole application shares the same Twilio client. */
public final class SmsNotificationService implements SmsService {

    private static SmsNotificationService instance;

    private TwilioRestClient client;
    private String phoneNumber;
    private boolean open = false;

    private SmsNotificationService() {
    }

    public static synchronized SmsNotificationService getInstance() {
        if (instance == null) {
            instance = new SmsNotificationService();
        }
        return instance;
    }

    /** Must be called once, when the application starts. */
    public void open(String accountSid, String authToken, String phoneNumber) {
        if (this.open) {
            throw new IllegalStateException("The SMS service is already open");
        }
        this.client = new TwilioRestClient.Builder(accountSid, authToken).build();
        this.phoneNumber = phoneNumber;
        this.open = true;
    }

    /** The SMS comes from the Twilio number, so the sender is written in the text. */
    @Override
    public void sendSms(String sender, String recipient, String message) {
        TwilioRestClient currentClient;
        String currentPhoneNumber;
      
            if (!this.open) {
                throw new IllegalStateException("The SMS service is closed");
            }
            currentClient = this.client;
            currentPhoneNumber = this.phoneNumber;
        

        // Outside the lock: a slow SMS must not block the others
        Message.creator(
                new PhoneNumber(recipient),
                new PhoneNumber(currentPhoneNumber),
                sender + ": " + message
        ).create(currentClient);
    }

    public boolean isOpen() {
        return this.open;
    }

    /** Must be called when the application stops. */
    public void close() {
        this.client = null;
        this.phoneNumber = null;
        this.open = false;
    }
}
