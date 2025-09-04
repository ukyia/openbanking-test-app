package com.openbanking.testapp.mock;

import com.openbanking.testapp.dto.BalanceDto;
import com.openbanking.testapp.dto.PaymentRequest;
import com.openbanking.testapp.dto.TransactionDto;
import com.openbanking.testapp.types.Iban;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@RestController
@RequestMapping("/mock/bank")
@Profile("mock")
public class MockBankController {

    private static final String CURRENCY = "EUR";

    private final Map<Iban, BigDecimal> balances = new ConcurrentHashMap<>();
    private final Map<Iban, Deque<TransactionDto>> transactions = new ConcurrentHashMap<>();

    public MockBankController() {
        seed(Iban.of("UA123456789012345678901234567892"), new BigDecimal("1000.00"));
        seed(Iban.of("UA123456789012345678901234567890"), new BigDecimal("0.00"));
    }

    @GetMapping("/accounts/{iban}/balance")
    public BalanceDto balance(@PathVariable Iban iban) {
        BigDecimal amount = balances.getOrDefault(iban, BigDecimal.ZERO);
        return new BalanceDto(iban, amount, CURRENCY);
    }

    @GetMapping("/accounts/{iban}/transactions")
    public List<TransactionDto> transactions(@PathVariable Iban iban,
                                             @RequestParam(defaultValue = "10") @Min(0) @Max(50) int limit) {
        Deque<TransactionDto> q = transactions.getOrDefault(iban, new ConcurrentLinkedDeque<>());
        return q.stream().limit(limit).toList();
    }

    @PostMapping("/payments")
    public Map<String, String> pay(@Valid @RequestBody PaymentRequest request) {
        if (!CURRENCY.equals(request.currency())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported currency");
        }

        Iban from = request.debtorIban();
        Iban to   = request.creditorIban();
        BigDecimal amount = request.amount();

        BigDecimal fromBal = balances.getOrDefault(from, BigDecimal.ZERO);
        if (fromBal.compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "INSUFFICIENT_FUNDS");
        }

        balances.put(from, fromBal.subtract(amount));
        balances.put(to, balances.getOrDefault(to, BigDecimal.ZERO).add(amount));

        OffsetDateTime now = OffsetDateTime.now();
        transactions.computeIfAbsent(from, k -> new ConcurrentLinkedDeque<>())
                .addFirst(new TransactionDto(UUID.randomUUID().toString(), now,
                        "Payment to " + to, amount.negate(), CURRENCY));
        transactions.computeIfAbsent(to, k -> new ConcurrentLinkedDeque<>())
                .addFirst(new TransactionDto(UUID.randomUUID().toString(), now,
                        "Payment from " + from, amount, CURRENCY));

        return Map.of("externalPaymentId", UUID.randomUUID().toString());
    }

    private void seed(Iban iban, BigDecimal amount) {
        balances.put(iban, amount);
        transactions.put(iban, new ConcurrentLinkedDeque<>());
    }
}
