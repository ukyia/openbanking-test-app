package com.openbanking.testapp.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TransactionDto(
        String id,
        OffsetDateTime bookedAt,
        String description,
        BigDecimal amount,
        String currency) {
}
