package com.example.banque_multi_operateurs.operator.infrastructure.service.bank;

import com.example.banque_multi_operateurs.operator.application.ports.out.NotificationModule;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.user.domaine.model.User;

public class BankNotificationModule implements NotificationModule {

    private final String sender;
    private final SmsService smsService;

    public BankNotificationModule(String sender, SmsService smsService) {
        this.sender = sender;
        this.smsService = smsService;
    }

    @Override
    public void notifyClient(User client, String message) {
        smsService.sendSms(this.sender, client.getPhoneNumber(), message);
    }
}
