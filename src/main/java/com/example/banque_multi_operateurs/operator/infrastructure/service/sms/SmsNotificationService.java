package com.example.banque_multi_operateurs.operator.infrastructure.service.sms;

import com.example.banque_multi_operateurs.operator.application.ports.out.SmsGateway;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;

public final class SmsNotificationService implements SmsService {

    private static SmsNotificationService instance;

    private SmsGateway gateway;

    private SmsNotificationService() {
    }

    public static synchronized SmsNotificationService getInstance() {
        if (instance == null) {
            instance = new SmsNotificationService();
        }
        return instance;
    }

    /** Chooses the provider. Calling it again replaces the provider. */
    public synchronized void open(SmsGateway gateway) {
        this.gateway = gateway;
    }

    /** The provider only knows a recipient and a message, so the sender is written in the text. */
    @Override
    public void sendSms(String sender, String recipient, String message) {
        SmsGateway currentGateway;
        
        currentGateway = this.gateway;
       
        if (currentGateway == null) {
            throw new IllegalStateException("The SMS service is closed");
        }

        currentGateway.sendSms(recipient, sender + ": " + message);
    }

    public synchronized boolean isOpen() {
        return this.gateway != null;
    }

    /** Must be called when the application stops. */
    public synchronized void close() {
        this.gateway = null;
    }
}
