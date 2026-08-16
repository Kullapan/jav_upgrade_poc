package com.example.orderms.controller;

import com.example.orderms.dto.PaymentRequest;
import com.example.orderms.dto.PaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MockPaymentGatewayController Unit Tests")
class MockPaymentGatewayControllerTest {

    private MockPaymentGatewayController sut;

    @BeforeEach
    void setUp() {
        sut = new MockPaymentGatewayController();
    }

    @Test
    @DisplayName("Given valid PaymentRequest when processPayment then return 200 OK with success PaymentResponse")
    void givenPaymentRequest_whenProcessPayment_thenReturnSuccessResponse() {
        // Arrange
        PaymentRequest request = PaymentRequest.builder()
                .orderId(123L)
                .amount(new BigDecimal("99.95"))
                .customerEmail("customer@example.com")
                .currency("USD")
                .build();

        // Act
        ResponseEntity<PaymentResponse> response = sut.processPayment(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        PaymentResponse body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getOrderId()).isEqualTo(123L);
        assertThat(body.getStatus()).isEqualTo("SUCCESS");
        assertThat(body.getTransactionId()).startsWith("TXN-");
        assertThat(body.getMessage()).isEqualTo("Payment processed successfully by internal mock gateway");
    }

    @Test
    @DisplayName("Given null PaymentRequest when processPayment then handle gracefully and return 200 OK")
    void givenNullRequest_whenProcessPayment_thenReturnSuccessWithNullOrderId() {
        // Act
        ResponseEntity<PaymentResponse> response = sut.processPayment(null);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        PaymentResponse body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getOrderId()).isNull();
        assertThat(body.getStatus()).isEqualTo("SUCCESS");
        assertThat(body.getTransactionId()).startsWith("TXN-");
    }
}
