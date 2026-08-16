package com.example.orderms.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomClientErrorHandler Unit Tests")
class CustomClientErrorHandlerTest {

    private CustomClientErrorHandler sut;

    @Mock
    private ClientHttpResponse response;

    @BeforeEach
    void setUp() {
        sut = new CustomClientErrorHandler();
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {"BAD_REQUEST", "UNAUTHORIZED", "FORBIDDEN", "NOT_FOUND", "UNPROCESSABLE_ENTITY"})
    @DisplayName("Given 4xx client error status when hasError then return true")
    void givenClientError_whenHasError_thenReturnTrue(HttpStatus status) throws IOException {
        // Arrange
        given(response.getStatusCode()).willReturn(status);

        // Act
        boolean result = sut.hasError(response);

        // Assert
        assertThat(result).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {"INTERNAL_SERVER_ERROR", "BAD_GATEWAY", "SERVICE_UNAVAILABLE", "GATEWAY_TIMEOUT"})
    @DisplayName("Given 5xx server error status when hasError then return true")
    void givenServerError_whenHasError_thenReturnTrue(HttpStatus status) throws IOException {
        // Arrange
        given(response.getStatusCode()).willReturn(status);

        // Act
        boolean result = sut.hasError(response);

        // Assert
        assertThat(result).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {"OK", "CREATED", "ACCEPTED", "NO_CONTENT", "MOVED_PERMANENTLY", "FOUND"})
    @DisplayName("Given 2xx or 3xx status when hasError then return false")
    void givenNonErrorStatus_whenHasError_thenReturnFalse(HttpStatus status) throws IOException {
        // Arrange
        given(response.getStatusCode()).willReturn(status);

        // Act
        boolean result = sut.hasError(response);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Given error ClientHttpResponse when handleError then read body and throw RuntimeException")
    void givenErrorResponse_whenHandleError_thenExtractBodyAndThrowException() throws IOException {
        // Arrange
        String responseBody = "{\"error\":\"insufficient_funds\",\"code\":4001}";
        given(response.getStatusCode()).willReturn(HttpStatus.BAD_REQUEST);
        given(response.getStatusText()).willReturn("Bad Request");
        given(response.getBody()).willReturn(new ByteArrayInputStream(responseBody.getBytes(StandardCharsets.UTF_8)));

        // Act & Assert
        assertThatThrownBy(() -> sut.handleError(response))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Payment Gateway Error: 400 BAD_REQUEST - Bad Request");
    }

    @Test
    @DisplayName("Given error ClientHttpResponse with URI and HttpMethod when handleError then delegate and throw RuntimeException")
    void givenErrorResponseWithUriAndMethod_whenHandleError_thenExtractBodyAndThrowException() throws IOException {
        // Arrange
        String responseBody = "{\"error\":\"server_error\"}";
        given(response.getStatusCode()).willReturn(HttpStatus.INTERNAL_SERVER_ERROR);
        given(response.getStatusText()).willReturn("Internal Server Error");
        given(response.getBody()).willReturn(new ByteArrayInputStream(responseBody.getBytes(StandardCharsets.UTF_8)));

        // Act & Assert
        assertThatThrownBy(() -> sut.handleError(URI.create("https://example.com/api"), HttpMethod.POST, response))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Payment Gateway Error: 500 INTERNAL_SERVER_ERROR - Internal Server Error");
    }
}
