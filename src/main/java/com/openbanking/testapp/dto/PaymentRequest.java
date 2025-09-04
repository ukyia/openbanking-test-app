package com.openbanking.testapp.dto;

import com.openbanking.testapp.types.Iban;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull
        Iban debtorIban,
        @NotNull
        Iban creditorIban,
        @Positive
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency) {
}
