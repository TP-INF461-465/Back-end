package com.example.banque_multi_operateurs.operator.infrastructure.service;

import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactory;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.ports.out.SmsService;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.infrastructure.service.bank.BankFactory;
import com.example.banque_multi_operateurs.operator.infrastructure.service.mobileMoney.MobileMoneyFactory;

public class ConcreteOperatorFactoryProvider implements OperatorFactoryProvider {

    private final SmsService smsService;

    public ConcreteOperatorFactoryProvider(SmsService smsService) {
        this.smsService = smsService;
    }

    @Override
    public OperatorFactory getFactory(Operator operator) {
        return switch (operator.getType()) {
            case BANK -> new BankFactory(operator, this.smsService);
            case MOBILE_MONEY -> new MobileMoneyFactory(operator, this.smsService);
        };
    }
}
