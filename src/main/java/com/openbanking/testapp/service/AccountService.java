package com.openbanking.testapp.service;

import com.openbanking.testapp.dto.BalanceDto;
import com.openbanking.testapp.dto.TransactionDto;
import com.openbanking.testapp.entity.Account;
import com.openbanking.testapp.external.ExternalBankClient;
import com.openbanking.testapp.repo.AccountRepository;
import com.openbanking.testapp.types.Iban;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private static final int MAX_TRANSACTIONS_LIMIT = 50;

    private final ExternalBankClient bankClient;
    private final AccountRepository repository;

    @Transactional
    public UUID onboard(Iban iban) {
        return repository.findByIban(iban)
                .map(Account::getId)
                .orElseGet(() -> {
                    var a = new Account();
                    a.setIban(iban);
                    return repository.save(a).getId();
                });
    }

    public BalanceDto getBalance(Iban iban) {
        return bankClient.getBalance(iban);
    }

    public List<TransactionDto> getTransactions(Iban iban,
                                                int limit) {
        validateLimit(limit);
        return bankClient.getTransactions(iban, limit);
    }

    private static void validateLimit(int limit) {
        if (limit <= 0 || limit > MAX_TRANSACTIONS_LIMIT) {
            throw new IllegalArgumentException("LIMIT_OUT_OF_RANGE");
        }
    }
}
