package com.example.banque_multi_operateurs.operator.infrastructure.service.mobileMoney;

import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.application.ports.out.ExternalAdapter;
import com.example.banque_multi_operateurs.operator.application.ports.out.NotificationModule;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactory;
import com.example.banque_multi_operateurs.operator.application.ports.out.RateCalculator;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

/** Factory of every operator of type MOBILE_MONEY. */
public class MobileMoneyFactory implements OperatorFactory {

    private final Operator operator;
    private final SmsService smsService;

    public MobileMoneyFactory(Operator operator, SmsService smsService) {
        this.operator = operator;
        this.smsService = smsService;
    }

    @Override
    public AccountValidator createAccountValidator() {
        return new MobileMoneyAccountValidator(this.operator);
    }

    @Override
    public RateCalculator createRateCalculator() {
        return new MobileMoneyRateCalculator(this.operator);
    }

    @Override
    public NotificationModule createNotificationModule() {
        return new MobileMoneyNotificationModule(this.operator.getName(), this.smsService);
    }

    @Override
    public ExternalAdapter createExternalAdapter() {
        return new MobileMoneyExternalAdapter();
    }

    public String getOperatorCode() {
        return this.operator.getCode();
    }
}
