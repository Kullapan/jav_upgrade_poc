package com.example.orderms.controller;

import com.example.orderms.dto.CreateOrderRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GlobalExceptionHandler Unit Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler sut;

    @BeforeEach
    void setUp() {
        sut = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Given MethodArgumentNotValidException when handleValidationExceptions then return 400 Bad Request with field error details")
    @SuppressWarnings("unchecked")
    void givenMethodArgumentNotValidException_whenHandleValidationExceptions_thenReturnBadRequestWithDetails() throws NoSuchMethodException {
        // Arrange
        CreateOrderRequest target = new CreateOrderRequest();
        BindingResult bindingResult = new BeanPropertyBindingResult(target, "createOrderRequest");
        bindingResult.addError(new FieldError("createOrderRequest", "customerEmail", "Customer email must be a valid email address"));
        bindingResult.addError(new FieldError("createOrderRequest", "customerName", "Customer name is required"));

        Method method = OrderController.class.getMethod("createOrder", CreateOrderRequest.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        MethodArgumentNotValidException validationException = new MethodArgumentNotValidException(parameter, bindingResult);

        // Act
        ResponseEntity<Map<String, Object>> response = sut.handleValidationExceptions(validationException);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Map<String, Object> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("status")).isEqualTo(400);
        assertThat(body.get("error")).isEqualTo("Validation Failed");
        assertThat(body.get("timestamp")).isNotNull();

        Map<String, String> details = (Map<String, String>) body.get("details");
        assertThat(details)
                .containsEntry("customerEmail", "Customer email must be a valid email address")
                .containsEntry("customerName", "Customer name is required");
    }

    @Test
    @DisplayName("Given RuntimeException when handleRuntimeException then return 500 Internal Server Error with error message")
    void givenRuntimeException_whenHandleRuntimeException_thenReturnInternalServerError() {
        // Arrange
        RuntimeException exception = new RuntimeException("Database connection timeout");

        // Act
        ResponseEntity<Map<String, Object>> response = sut.handleRuntimeException(exception);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);

        Map<String, Object> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("status")).isEqualTo(500);
        assertThat(body.get("error")).isEqualTo("Database connection timeout");
        assertThat(body.get("timestamp")).isNotNull();
    }
}
