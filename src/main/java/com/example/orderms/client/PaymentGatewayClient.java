package com.example.orderms.client;

import com.example.orderms.config.AppFeatureProperties;
import com.example.orderms.dto.PaymentRequest;
import com.example.orderms.dto.PaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

/**
 * Breaking Point 1: External API Client using RestTemplate configured with Apache HttpClient 4.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentGatewayClient {

    private final RestTemplate restTemplate;
    private final AppFeatureProperties featureProperties;

    public PaymentResponse processPayment(PaymentRequest paymentRequest) {
        log.info("Sending payment request for order ID: {} to external gateway: {}",
                paymentRequest.getOrderId(), featureProperties.getPaymentGatewayUrl());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<PaymentRequest> requestEntity = new HttpEntity<>(paymentRequest, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    featureProperties.getPaymentGatewayUrl(),
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            log.info("Payment gateway response status: {}", response.getStatusCode());

            // Mock success response
            String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            return PaymentResponse.builder()
                    .orderId(paymentRequest.getOrderId())
                    .transactionId(transactionId)
                    .status("SUCCESS")
                    .message("Payment processed successfully by external gateway")
                    .build();

        } catch (Exception e) {
            log.error("Payment processing failed: {}", e.getMessage(), e);
            throw new RuntimeException("Payment processing failed: " + e.getMessage(), e);
        }
    }
}
