package com.example.banque_multi_operateurs.operator.infrastructure.service.mobileMoney;

import com.example.banque_multi_operateurs.operator.application.ports.out.NotificationModule;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.user.domaine.model.User;

public class MobileMoneyNotificationModule implements NotificationModule {

    private final String sender;
    private final SmsService smsService;

    public MobileMoneyNotificationModule(String sender, SmsService smsService) {
        this.sender = sender;
        this.smsService = smsService;
    }

    @Override
    public void notifyClient(User client, String message) {
        smsService.sendSms(this.sender, client.getPhoneNumber(), message);
    }
}
