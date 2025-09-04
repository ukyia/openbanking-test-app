package com.openbanking.testapp.external;

import com.openbanking.testapp.dto.BalanceDto;
import com.openbanking.testapp.dto.PaymentRequest;
import com.openbanking.testapp.dto.TransactionDto;
import com.openbanking.testapp.types.Iban;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.io.IOException;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExternalBankClient {

    private final WebClient webClient;

    @Value("3000")
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration timeout;

    @Retryable(
            include = {WebClientRequestException.class, IOException.class, TimeoutException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 200, multiplier = 1.5, random = true)
    )
    public BalanceDto getBalance(Iban iban) {
        log.debug("Calling external balance for iban={}", iban);
        return webClient.get()
                .uri("/accounts/{iban}/balance", iban.raw())
                .retrieve()
                .onStatus(HttpStatusCode::isError, ClientResponse::createException)
                .bodyToMono(BalanceDto.class)
                .timeout(timeout)
                .block();
    }

    @Retryable(
            include = {WebClientRequestException.class, IOException.class, TimeoutException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 200, multiplier = 1.5, random = true)
    )
    public List<TransactionDto> getTransactions(Iban iban,
                                                int limit) {
        log.debug("Calling external transactions for iban={} limit={}", iban, limit);
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/accounts/{iban}/transactions")
                        .queryParam("limit", limit)
                        .build(iban.raw()))
                .retrieve()
                .onStatus(HttpStatusCode::isError, ClientResponse::createException)
                .bodyToFlux(TransactionDto.class)
                .collectList()
                .timeout(timeout)
                .block();
    }

    @Retryable(
            include = {WebClientRequestException.class, IOException.class, TimeoutException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 200, multiplier = 1.5, random = true)
    )
    public String initiatePayment(PaymentRequest request) {
        log.debug("Calling external payment debtor={} creditor={} amount={} {}",
                request.debtorIban(), request.creditorIban(), request.amount(), request.currency());
        return webClient.post()
                .uri("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, ClientResponse::createException)
                .bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
                .map(m -> m.get("externalPaymentId"))
                .timeout(timeout)
                .block();
    }
}
