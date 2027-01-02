package com.example.banque_multi_operateurs.operator.application.ports.out;

/** What the application expects from any SMS provider. */
public interface SmsGateway {

    /** Throws an IllegalStateException when the provider refuses the SMS. */
    void sendSms(String recipient, String message);
}
