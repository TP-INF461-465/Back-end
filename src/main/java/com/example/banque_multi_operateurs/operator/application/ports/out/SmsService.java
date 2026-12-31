package com.example.banque_multi_operateurs.operator.application.ports.out;

public interface SmsService {

    void sendSms(String sender, String recipient, String message);
}
