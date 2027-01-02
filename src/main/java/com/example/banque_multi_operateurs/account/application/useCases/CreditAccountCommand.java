package com.example.banque_multi_operateurs.account.application.useCases;

import java.math.BigDecimal;

public record CreditAccountCommand(String id, BigDecimal amount) {
}
