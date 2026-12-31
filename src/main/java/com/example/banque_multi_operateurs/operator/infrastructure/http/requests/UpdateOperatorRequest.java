package com.example.banque_multi_operateurs.operator.infrastructure.http.requests;

import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorCommand;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** JSON body sent to update an operator. */
public record UpdateOperatorRequest(
        @NotBlank String name,
        @NotNull @Positive BigDecimal maxAmount,
        /* Rates between 0 and 1: 0.01 is 1%. */
        @NotNull @DecimalMin("0") @DecimalMax("1") @Digits(integer = 1, fraction = 4) BigDecimal depositRate,
        @NotNull @DecimalMin("0") @DecimalMax("1") @Digits(integer = 1, fraction = 4) BigDecimal withdrawalRate,
        @NotNull @DecimalMin("0") @DecimalMax("1") @Digits(integer = 1, fraction = 4) BigDecimal transferRate) {

    /** The id comes from the URL. */
    public UpdateOperatorCommand toCommand(String id) {
        return new UpdateOperatorCommand(id, name, maxAmount, depositRate, withdrawalRate, transferRate);
    }
}
