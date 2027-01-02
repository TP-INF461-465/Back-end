package com.example.banque_multi_operateurs.transaction.infrastructure.http.requests;

import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.transaction.application.useCases.CreateTransactionCommand;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** JSON body sent to create a transaction. No source for a DEPOSIT, no destination for a WITHDRAWAL. */
public record CreateTransactionRequest(
        @NotBlank @Pattern(regexp = "DEPOSIT|WITHDRAWAL|TRANSFER", message = "must be DEPOSIT, WITHDRAWAL or TRANSFER")
        String type,
        String sourceAccountId,
        String destinationAccountId,
        @NotNull @Positive @Digits(integer = 15, fraction = 2) BigDecimal amount) {

    public CreateTransactionCommand toCommand() {
        return new CreateTransactionCommand(
                TransactionType.valueOf(type), sourceAccountId, destinationAccountId, amount);
    }
}
