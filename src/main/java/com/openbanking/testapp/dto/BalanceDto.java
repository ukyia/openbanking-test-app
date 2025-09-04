package com.openbanking.testapp.dto;

import com.openbanking.testapp.types.Iban;

import java.math.BigDecimal;

public record BalanceDto(
        Iban iban,
        BigDecimal amount,
        String currency) {
}
