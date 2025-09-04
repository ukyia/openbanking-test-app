package com.openbanking.testapp.dto;

import java.util.UUID;

public record PaymentResponse(
        UUID paymentId,
        String status,
        String externalPaymentId) {
}
