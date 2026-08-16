package com.example.orderms.controller;

import com.example.orderms.domain.OrderStatus;
import com.example.orderms.dto.CreateOrderRequest;
import com.example.orderms.dto.OrderResponse;
import com.example.orderms.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderController Unit Tests")
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController sut;

    @Test
    @DisplayName("When ping then return status UP")
    void whenPing_thenReturnStatusUp() {
        // Act
        Map<String, Object> result = sut.ping();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.get("status")).isEqualTo("UP");
    }

    @Nested
    @DisplayName("createOrder Endpoint Tests")
    class CreateOrderEndpointTests {

        @Test
        @DisplayName("Given valid CreateOrderRequest when createOrder then invoke orderService and return response")
        void givenValidRequest_whenCreateOrder_thenReturnCreatedOrder() {
            // Arrange
            CreateOrderRequest request = CreateOrderRequest.builder()
                    .customerName("Alice Smith")
                    .customerEmail("alice@example.com")
                    .totalAmount(new BigDecimal("150.00"))
                    .build();

            OrderResponse response = OrderResponse.builder()
                    .id(1L)
                    .customerName("Alice Smith")
                    .customerEmail("alice@example.com")
                    .totalAmount(new BigDecimal("150.00"))
                    .status(OrderStatus.CREATED)
                    .createdAt(LocalDateTime.now())
                    .build();

            given(orderService.createOrder(request)).willReturn(response);

            // Act
            OrderResponse actual = sut.createOrder(request);

            // Assert
            assertThat(actual).isNotNull();
            assertThat(actual.getId()).isEqualTo(1L);
            assertThat(actual.getStatus()).isEqualTo(OrderStatus.CREATED);
            then(orderService).should(times(1)).createOrder(request);
        }
    }

    @Nested
    @DisplayName("getOrderById Endpoint Tests")
    class GetOrderByIdEndpointTests {

        @Test
        @DisplayName("Given existing ID when getOrderById then return 200 OK with OrderResponse")
        void givenExistingId_whenGetOrderById_thenReturnOkWithResponse() {
            // Arrange
            Long orderId = 42L;
            OrderResponse response = OrderResponse.builder()
                    .id(orderId)
                    .customerName("Bob")
                    .customerEmail("bob@example.com")
                    .totalAmount(new BigDecimal("80.00"))
                    .status(OrderStatus.CREATED)
                    .build();

            given(orderService.getOrderById(orderId)).willReturn(response);

            // Act
            ResponseEntity<OrderResponse> result = sut.getOrderById(orderId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).isEqualTo(response);
            then(orderService).should(times(1)).getOrderById(orderId);
        }
    }

    @Nested
    @DisplayName("getOrders Endpoint Tests")
    class GetOrdersEndpointTests {

        @Test
        @DisplayName("Given status and email params when getOrders then return 200 OK with list of orders")
        void givenStatusAndEmail_whenGetOrders_thenReturnOkWithList() {
            // Arrange
            String status = "PAID";
            String email = "bob@example.com";
            OrderResponse response = OrderResponse.builder()
                    .id(10L)
                    .customerName("Bob")
                    .customerEmail(email)
                    .status(OrderStatus.PAID)
                    .build();
            List<OrderResponse> responses = Collections.singletonList(response);

            given(orderService.getOrders(status, email)).willReturn(responses);

            // Act
            ResponseEntity<List<OrderResponse>> result = sut.getOrders(status, email);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).hasSize(1);
            assertThat(result.getBody().get(0).getStatus()).isEqualTo(OrderStatus.PAID);
            then(orderService).should(times(1)).getOrders(status, email);
        }

        @Test
        @DisplayName("Given null query params when getOrders then return 200 OK with all orders")
        void givenNullParams_whenGetOrders_thenReturnOkWithAllOrders() {
            // Arrange
            given(orderService.getOrders(null, null)).willReturn(Collections.emptyList());

            // Act
            ResponseEntity<List<OrderResponse>> result = sut.getOrders(null, null);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).isEmpty();
            then(orderService).should(times(1)).getOrders(null, null);
        }
    }

    @Nested
    @DisplayName("payOrder Endpoint Tests")
    class PayOrderEndpointTests {

        @Test
        @DisplayName("Given valid ID when payOrder then return 200 OK with updated OrderResponse")
        void givenValidId_whenPayOrder_thenReturnOkWithPaidOrder() {
            // Arrange
            Long orderId = 55L;
            OrderResponse paidResponse = OrderResponse.builder()
                    .id(orderId)
                    .customerName("Charlie")
                    .status(OrderStatus.PAID)
                    .paymentTransactionId("TXN-12345678")
                    .build();

            given(orderService.payOrder(orderId)).willReturn(paidResponse);

            // Act
            ResponseEntity<OrderResponse> result = sut.payOrder(orderId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).isEqualTo(paidResponse);
            assertThat(result.getBody().getStatus()).isEqualTo(OrderStatus.PAID);
            then(orderService).should(times(1)).payOrder(orderId);
        }
    }
}
