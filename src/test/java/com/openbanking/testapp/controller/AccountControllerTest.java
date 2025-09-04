package com.openbanking.testapp.controller;

import com.openbanking.testapp.config.IbanMvcConverter;
import com.openbanking.testapp.dto.BalanceDto;
import com.openbanking.testapp.dto.TransactionDto;
import com.openbanking.testapp.service.AccountService;
import com.openbanking.testapp.types.Iban;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AccountController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(IbanMvcConverter.class)
class AccountControllerTest {

    private static final Iban IBAN = Iban.of("UA123456789012345678901234567892");

    @Autowired
    private MockMvc mvc;

    @MockBean
    private AccountService accountService;

    @Test
    @DisplayName("GET /api/accounts/{iban}/balance returns 200 and JSON")
    void balance_ok() throws Exception {
        given(accountService.getBalance(IBAN))
                .willReturn(new BalanceDto(IBAN, new BigDecimal("100.00"), "EUR"));

        mvc.perform(get("/api/accounts/{iban}/balance", IBAN.raw())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.iban").value(IBAN.raw()))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("GET /api/accounts/{iban}/transactions respects limit")
    void transactions_ok() throws Exception {
        given(accountService.getTransactions(IBAN, 2))
                .willReturn(List.of(
                        new TransactionDto("t1", OffsetDateTime.now(), "d1", new BigDecimal("-10.00"), "EUR"),
                        new TransactionDto("t2", OffsetDateTime.now(), "d2", new BigDecimal("10.00"), "EUR")
                ));

        mvc.perform(get("/api/accounts/{iban}/transactions", IBAN.raw())
                        .param("limit", "2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].currency").value("EUR"))
                .andExpect(jsonPath("$[1].amount").value(10.00));
    }
}
