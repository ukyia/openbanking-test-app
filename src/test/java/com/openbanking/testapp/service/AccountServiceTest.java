package com.openbanking.testapp.service;

import com.openbanking.testapp.dto.BalanceDto;
import com.openbanking.testapp.dto.TransactionDto;
import com.openbanking.testapp.entity.Account;
import com.openbanking.testapp.external.ExternalBankClient;
import com.openbanking.testapp.repo.AccountRepository;
import com.openbanking.testapp.types.Iban;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    ExternalBankClient bankClient;

    @Mock
    AccountRepository repository;

    @InjectMocks
    AccountService service;

    private static final Iban IBAN = Iban.of("UA123456789012345678901234567892");

    @Test
    void onboard_creates_when_missing_and_returns_id_when_exists() {
        given(repository.findByIban(IBAN)).willReturn(Optional.empty());
        Account saved = new Account();
        UUID id = UUID.randomUUID();
        saved.setId(id);
        saved.setIban(IBAN);
        given(repository.save(org.mockito.ArgumentMatchers.any(Account.class))).willAnswer(inv -> {
            Account a = inv.getArgument(0);
            a.setId(id);
            return a;
        });

        UUID got = service.onboard(IBAN);
        assertThat(got).isEqualTo(id);

        given(repository.findByIban(IBAN)).willReturn(Optional.of(saved));
        assertThat(service.onboard(IBAN)).isEqualTo(id);
    }

    @Test
    void getBalance_delegates_to_bankClient() {
        BalanceDto dto = new BalanceDto(IBAN, new BigDecimal("123.45"), "EUR");
        given(bankClient.getBalance(IBAN)).willReturn(dto);

        BalanceDto res = service.getBalance(IBAN);

        assertThat(res).isSameAs(dto);
        verify(bankClient).getBalance(IBAN);
    }

    @Test
    void getTransactions_valid_limit_is_passed_through() {
        List<TransactionDto> list = List.of(
                new TransactionDto("t1", java.time.OffsetDateTime.now(), "d", new BigDecimal("1.00"), "EUR")
        );
        given(bankClient.getTransactions(IBAN, 5)).willReturn(list);

        List<TransactionDto> res = service.getTransactions(IBAN, 5);

        assertThat(res).hasSize(1);
        verify(bankClient).getTransactions(IBAN, 5);
    }

    @Test
    void getTransactions_invalid_limit_throws() {
        assertThatThrownBy(() -> service.getTransactions(IBAN, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("LIMIT_OUT_OF_RANGE");

        assertThatThrownBy(() -> service.getTransactions(IBAN, 51))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("LIMIT_OUT_OF_RANGE");
    }
}
