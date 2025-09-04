package com.openbanking.testapp.service;

import com.openbanking.testapp.dto.PaymentRequest;
import com.openbanking.testapp.dto.PaymentResponse;
import com.openbanking.testapp.entity.Payment;
import com.openbanking.testapp.entity.PaymentStatus;
import com.openbanking.testapp.external.ExternalBankClient;
import com.openbanking.testapp.logging.PaymentAuditLogger;
import com.openbanking.testapp.repo.PaymentRepository;
import com.openbanking.testapp.types.Iban;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    PaymentAuditLogger audit;

    @Mock
    PaymentRepository payments;

    @Mock
    ExternalBankClient bankClient;

    @InjectMocks
    PaymentService service;

    private static final Iban FROM = Iban.of("UA123456789012345678901234567892");
    private static final Iban TO   = Iban.of("UA123456789012345678901234567890");
    private static final PaymentRequest REQ = new PaymentRequest(FROM, TO, new BigDecimal("100.00"), "EUR");

    @Test
    void creates_calls_external_and_marks_completed() {
        given(payments.findByIdempotencyKey("K")).willReturn(Optional.empty());
        given(payments.saveAndFlush(any(Payment.class))).willAnswer(inv -> inv.getArgument(0));
        given(bankClient.initiatePayment(REQ)).willReturn("ext-1");

        PaymentResponse res = service.initiate(REQ, Optional.of("K"));

        assertThat(res.status()).isEqualTo("COMPLETED");
        assertThat(res.externalPaymentId()).isEqualTo("ext-1");
        verify(audit).created(any(Payment.class), eq("K"));
        verify(audit).completed(any(Payment.class), eq("ext-1"));
    }

    @Test
    void idempotency_returns_existing_and_does_not_call_external() {
        Payment p = new Payment();
        UUID id = UUID.randomUUID();
        p.setId(id);
        p.setStatus(PaymentStatus.COMPLETED);
        p.setExternalPaymentId("ext-old");
        given(payments.findByIdempotencyKey("K")).willReturn(Optional.of(p));

        PaymentResponse res = service.initiate(REQ, Optional.of("K"));

        assertThat(res.paymentId()).isEqualTo(id);
        assertThat(res.status()).isEqualTo("COMPLETED");
        assertThat(res.externalPaymentId()).isEqualTo("ext-old");
        verifyNoInteractions(bankClient);
    }

    @Test
    void external_failure_marks_failed() {
        given(payments.findByIdempotencyKey("K")).willReturn(Optional.empty());
        given(payments.saveAndFlush(any(Payment.class))).willAnswer(inv -> inv.getArgument(0));
        given(bankClient.initiatePayment(REQ)).willThrow(new RuntimeException("boom"));

        PaymentResponse res = service.initiate(REQ, Optional.of("K"));

        assertThat(res.status()).isEqualTo("FAILED");
        assertThat(res.externalPaymentId()).isNull();
        verify(audit).failed(any(Payment.class), eq("EXTERNAL_ERROR"));
    }
}
