package com.openbanking.testapp.controller;

import com.openbanking.testapp.dto.PaymentRequest;
import com.openbanking.testapp.dto.PaymentResponse;
import com.openbanking.testapp.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponse> initiate(@Valid @RequestBody PaymentRequest request,
                                                    @RequestHeader(value="Idempotency-Key", required=false)
                                                    String idem){
        var response = paymentService.initiate(request, Optional.ofNullable(idem));
        return ResponseEntity.ok(response);
    }
}
