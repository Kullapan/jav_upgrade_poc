package com.example.orderms.controller;

import com.example.orderms.dto.PaymentRequest;
import com.example.orderms.dto.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Internal Mock Payment Gateway endpoint replacing external third-party dependencies (e.g. httpbin.org).
 */
@Slf4j
@RestController
@RequestMapping("/api/public/mock-payment-gateway")
public class MockPaymentGatewayController {

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest paymentRequest) {
        log.info("Mock Payment Gateway received payment request for order ID: {}, amount: {}",
                paymentRequest != null ? paymentRequest.getOrderId() : null,
                paymentRequest != null ? paymentRequest.getAmount() : null);

        Long orderId = paymentRequest != null ? paymentRequest.getOrderId() : null;
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        PaymentResponse response = PaymentResponse.builder()
                .orderId(orderId)
                .transactionId(transactionId)
                .status("SUCCESS")
                .message("Payment processed successfully by internal mock gateway")
                .build();

        return ResponseEntity.ok(response);
    }
}
