package com.example.banque_multi_operateurs.account.application.useCases;

public record CreateAccountCommand(
        String number,
        String userId,
        String operatorId,
        String currency) {
}
