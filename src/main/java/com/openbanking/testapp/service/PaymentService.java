package com.openbanking.testapp.service;

import com.openbanking.testapp.dto.PaymentRequest;
import com.openbanking.testapp.dto.PaymentResponse;
import com.openbanking.testapp.entity.Payment;
import com.openbanking.testapp.entity.PaymentStatus;
import com.openbanking.testapp.external.ExternalBankClient;
import com.openbanking.testapp.logging.PaymentAuditLogger;
import com.openbanking.testapp.repo.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentAuditLogger paymentAuditLogger;
    private final PaymentRepository payments;
    private final ExternalBankClient bankClient;

    @Transactional
    public PaymentResponse initiate(PaymentRequest request,
                                    Optional<String> idemOpt) {
        String idempotencyKey = idemOpt.orElseGet(() -> UUID.randomUUID().toString());

        var existing = payments.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            var p = existing.get();
            return new PaymentResponse(p.getId(), p.getStatus().name(), p.getExternalPaymentId());
        }

        Payment payment = new Payment();
        payment.setDebtorIban(request.debtorIban());
        payment.setCreditorIban(request.creditorIban());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency());
        payment.setIdempotencyKey(idempotencyKey);
        payment.setStatus(PaymentStatus.PENDING);

        payments.saveAndFlush(payment);
        paymentAuditLogger.created(payment, idempotencyKey);

        try {
            String externalId = bankClient.initiatePayment(request);

            payment.setExternalPaymentId(externalId);
            payment.setStatus(PaymentStatus.COMPLETED);
            paymentAuditLogger.completed(payment, externalId);

        } catch (RuntimeException ex) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("EXTERNAL_ERROR");
            paymentAuditLogger.failed(payment, "EXTERNAL_ERROR");
        }

        return new PaymentResponse(payment.getId(), payment.getStatus().name(), payment.getExternalPaymentId());
    }
}
