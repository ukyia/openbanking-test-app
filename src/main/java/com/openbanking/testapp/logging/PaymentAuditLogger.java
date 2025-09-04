package com.openbanking.testapp.logging;

import com.openbanking.testapp.entity.Payment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class PaymentAuditLogger {

    private static void withMdc(UUID paymentId,
                                Runnable r) {
        if (paymentId != null) MDC.put(MdcKeys.PAYMENT_ID, paymentId.toString());
        try {
            r.run();
        } finally {
            if (paymentId != null) {
                MDC.remove(MdcKeys.PAYMENT_ID);
            }
        }
    }

    public void created(Payment payment,
                        String idem) {
        withMdc(payment.getId(), () ->
                log.info("event=PAYMENT_CREATED debtor={} creditor={} amount={} currency={} idem={}",
                        payment.getDebtorIban(), payment.getCreditorIban(), payment.getAmount(),
                        payment.getCurrency(), idem)
        );
    }

    public void completed(Payment payment,
                          String externalPaymentId) {
        withMdc(payment.getId(), () ->
                log.info("event=PAYMENT_COMPLETED externalId={}", externalPaymentId)
        );
    }

    public void failed(Payment payment,
                       String reason) {
        withMdc(payment.getId(), () ->
                log.info("event=PAYMENT_FAILED reason={}", reason)
        );
    }
}
