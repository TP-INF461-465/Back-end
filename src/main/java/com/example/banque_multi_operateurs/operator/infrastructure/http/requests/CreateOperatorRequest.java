package com.example.banque_multi_operateurs.operator.infrastructure.http.requests;

import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorCommand;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** JSON body sent to create an operator. */
public record CreateOperatorRequest(
        @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]*", message = "must look like BANK_A")
        String code,
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "BANK|MOBILE_MONEY", message = "must be BANK or MOBILE_MONEY")
        String type,
        @NotNull @Positive BigDecimal maxAmount,
        /* Rates between 0 and 1: 0.01 is 1%. */
        @NotNull @DecimalMin("0") @DecimalMax("1") @Digits(integer = 1, fraction = 4) BigDecimal depositRate,
        @NotNull @DecimalMin("0") @DecimalMax("1") @Digits(integer = 1, fraction = 4) BigDecimal withdrawalRate,
        @NotNull @DecimalMin("0") @DecimalMax("1") @Digits(integer = 1, fraction = 4) BigDecimal transferRate,
        /* Optional: some operators have no prefix. */
        @Pattern(regexp = "[0-9]{0,5}", message = "must contain at most 5 digits")
        String accountPrefix) {

    /** createdBy is the id of the logged-in user: it never comes from the body. */
    public CreateOperatorCommand toCommand(String createdBy) {
        return new CreateOperatorCommand(code, name, OperatorType.valueOf(type), createdBy,
                maxAmount, depositRate, withdrawalRate, transferRate, accountPrefix);
    }
}
