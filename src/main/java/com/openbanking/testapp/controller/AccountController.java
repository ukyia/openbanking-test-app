package com.openbanking.testapp.controller;

import com.openbanking.testapp.dto.AccountRequest;
import com.openbanking.testapp.dto.AccountResponse;
import com.openbanking.testapp.dto.BalanceDto;
import com.openbanking.testapp.dto.TransactionDto;
import com.openbanking.testapp.service.AccountService;
import com.openbanking.testapp.types.Iban;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
@AllArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @GetMapping("/{iban}/balance")
    public ResponseEntity<BalanceDto> getBalanceById(@PathVariable Iban iban) {
        return ResponseEntity.ok(accountService.getBalance(iban));
    }

    @GetMapping("/{iban}/transactions")
    public ResponseEntity<List<TransactionDto>> getTransactionsById(@PathVariable Iban iban,
                                                                    @RequestParam(defaultValue = "10") @Min(0) @Max(50)
                                                                    int limit) {
        return ResponseEntity.ok(accountService.getTransactions(iban, limit));
    }
}
