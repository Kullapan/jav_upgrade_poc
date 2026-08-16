package com.example.orderms.client;

import com.example.orderms.config.AppFeatureProperties;
import com.example.orderms.dto.PaymentRequest;
import com.example.orderms.dto.PaymentResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentGatewayClient Unit Tests")
class PaymentGatewayClientTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private AppFeatureProperties featureProperties;

    @InjectMocks
    private PaymentGatewayClient sut;

    @Captor
    private ArgumentCaptor<HttpEntity<PaymentRequest>> requestEntityCaptor;

    @Test
    @DisplayName("Given valid PaymentRequest when processPayment then post to gateway URL and return SUCCESS PaymentResponse")
    void givenValidPaymentRequest_whenProcessPayment_thenReturnSuccessResponse() {
        // Arrange
        String gatewayUrl = "https://payment.example.com/api/v1/charge";
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .orderId(123L)
                .amount(new BigDecimal("99.95"))
                .customerEmail("customer@example.com")
                .currency("USD")
                .build();

        given(featureProperties.getPaymentGatewayUrl()).willReturn(gatewayUrl);
        given(restTemplate.exchange(
                eq(gatewayUrl),
                eq(HttpMethod.POST),
                any(),
                eq(String.class)
        )).willReturn(new ResponseEntity<>("{\"status\":\"OK\"}", HttpStatus.OK));

        // Act
        PaymentResponse response = sut.processPayment(paymentRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getOrderId()).isEqualTo(123L);
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getTransactionId()).startsWith("TXN-");
        assertThat(response.getMessage()).isEqualTo("Payment processed successfully by external gateway");

        then(restTemplate).should(times(1)).exchange(
                eq(gatewayUrl),
                eq(HttpMethod.POST),
                requestEntityCaptor.capture(),
                eq(String.class)
        );

        HttpEntity<PaymentRequest> capturedEntity = requestEntityCaptor.getValue();
        assertThat(capturedEntity.getBody()).isEqualTo(paymentRequest);
        assertThat(capturedEntity.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
    }

    @Test
    @DisplayName("Given RestTemplate throws exception when processPayment then throw RuntimeException with cause")
    void givenRestTemplateThrowsException_whenProcessPayment_thenThrowRuntimeException() {
        // Arrange
        String gatewayUrl = "https://payment.example.com/api/v1/charge";
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .orderId(456L)
                .amount(new BigDecimal("50.00"))
                .customerEmail("error@example.com")
                .currency("USD")
                .build();

        given(featureProperties.getPaymentGatewayUrl()).willReturn(gatewayUrl);
        given(restTemplate.exchange(
                eq(gatewayUrl),
                eq(HttpMethod.POST),
                any(),
                eq(String.class)
        )).willThrow(new RestClientException("Connection timed out"));

        // Act & Assert
        assertThatThrownBy(() -> sut.processPayment(paymentRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Payment processing failed: Connection timed out")
                .hasCauseInstanceOf(RestClientException.class);

        then(restTemplate).should(times(1)).exchange(
                eq(gatewayUrl),
                eq(HttpMethod.POST),
                any(),
                eq(String.class)
        );
    }
}
