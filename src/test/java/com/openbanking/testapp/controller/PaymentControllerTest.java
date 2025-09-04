package com.openbanking.testapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openbanking.testapp.dto.PaymentRequest;
import com.openbanking.testapp.dto.PaymentResponse;
import com.openbanking.testapp.service.PaymentService;
import com.openbanking.testapp.types.Iban;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PaymentService paymentService;

    @Test
    void initiate_ok() throws Exception {
        Iban from = Iban.of("UA123456789012345678901234567892");
        Iban to   = Iban.of("UA123456789012345678901234567890");
        PaymentRequest req = new PaymentRequest(from, to, new BigDecimal("100.00"), "EUR");

        UUID pid = UUID.randomUUID();
        given(paymentService.initiate(eq(req), any()))
                .willReturn(new PaymentResponse(pid, "COMPLETED", "ext-42"));

        mvc.perform(post("/api/payments/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(pid.toString()))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.externalPaymentId").value("ext-42"));
    }
}
