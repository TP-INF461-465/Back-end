package com.example.banque_multi_operateurs.operator.application.ports.out;

/** Creates the family of objects of one operator: they are made to work together. */
public interface OperatorFactory {

    AccountValidator createAccountValidator();

    RateCalculator createRateCalculator();

    NotificationModule createNotificationModule();

    ExternalAdapter createExternalAdapter();
}
