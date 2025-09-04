package com.openbanking.testapp.it;

import com.openbanking.testapp.dto.BalanceDto;
import com.openbanking.testapp.dto.PaymentRequest;
import com.openbanking.testapp.dto.PaymentResponse;
import com.openbanking.testapp.types.Iban;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles({"test","mock"})
class ApiIntegrationTest {

    @Autowired
    TestRestTemplate rest;

    private static final String FROM = "UA123456789012345678901234567892";
    private static final String TO   = "UA123456789012345678901234567890";
    private static final int PORT = pickFreePort();
    private static final String UUID_Vx_REGEX =
            "^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$";
    private static String base(String path) {
        return "http://localhost:" + PORT + path;
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("server.port", () -> PORT);
        r.add("external.bank.base-url", () -> "http://localhost:" + PORT + "/mock/bank");
        r.add("spring.security.oauth2.client.provider.mockprovider.token-uri",
                () -> "http://localhost:" + PORT + "/mock/oauth/token");
    }

    private static int pickFreePort() {
        try (java.net.ServerSocket socket = new java.net.ServerSocket(0)) {
            socket.setReuseAddress(true);
            return socket.getLocalPort();
        } catch (java.io.IOException e) {
            throw new RuntimeException("Cannot pick free port", e);
        }
    }

    @Test
    void end_to_end_payment_flow_and_idempotency() {
        assertThat(balance(FROM).amount()).isEqualByComparingTo("1000.00");

        PaymentRequest req100 = new PaymentRequest(
                Iban.of(FROM), Iban.of(TO), new BigDecimal("100.00"), "EUR");
        HttpEntity<PaymentRequest> idem = entityWithIdemKey(req100, "IDEM-1");

        PaymentResponse p1 = rest.exchange(
                base("/api/payments/initiate"), HttpMethod.POST, idem, PaymentResponse.class
        ).getBody();

        assertThat(p1).isNotNull();
        assertThat(p1.status()).isEqualTo("COMPLETED");
        assertThat(p1.paymentId().toString()).matches(UUID_Vx_REGEX);
        assertThat(p1.externalPaymentId()).isNotBlank();

        PaymentResponse p2 = rest.exchange(
                base("/api/payments/initiate"), HttpMethod.POST, idem, PaymentResponse.class
        ).getBody();

        assertThat(p2).isNotNull();
        assertThat(p2.paymentId()).isEqualTo(p1.paymentId());
        assertThat(p2.externalPaymentId()).isEqualTo(p1.externalPaymentId());
        assertThat(p2.status()).isEqualTo(p1.status());

        assertThat(balance(FROM).amount()).isEqualByComparingTo("900.00");
        assertThat(balance(TO).amount()).isEqualByComparingTo("100.00");
    }

    @Test
    void insufficient_funds_results_in_failed_status() {
        PaymentRequest req = new PaymentRequest(Iban.of(TO), Iban.of(FROM), new BigDecimal("2000.00"), "EUR");

        ResponseEntity<PaymentResponse> r = rest.postForEntity(
                base("/api/payments/initiate"), req, PaymentResponse.class);

        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).isNotNull();
        assertThat(r.getBody().status()).isEqualTo("FAILED");
        assertThat(r.getBody().externalPaymentId()).isNull();
    }

    private BalanceDto balance(String iban) {
        return rest.getForObject(base("/api/accounts/{iban}/balance"), BalanceDto.class, iban);
    }

    private static HttpEntity<PaymentRequest> entityWithIdemKey(PaymentRequest body,
                                                                String key) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Idempotency-Key", key);
        return new HttpEntity<>(body, headers);
    }
}
