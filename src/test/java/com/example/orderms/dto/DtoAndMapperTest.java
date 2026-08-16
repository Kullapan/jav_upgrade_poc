package com.example.orderms.dto;

import com.example.orderms.domain.OrderEntity;
import com.example.orderms.domain.OrderStatus;
import com.example.orderms.mapper.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DTOs and OrderMapper Unit Tests")
class DtoAndMapperTest {

    private OrderMapper orderMapper;

    @BeforeEach
    void setUp() {
        orderMapper = Mappers.getMapper(OrderMapper.class);
    }

    @Nested
    @DisplayName("OrderMapper Tests")
    class OrderMapperTests {

        @Test
        @DisplayName("Given CreateOrderRequest when toEntity then map mapped fields and ignore generated ones")
        void givenCreateOrderRequest_whenToEntity_thenMapFields() {
            CreateOrderRequest request = CreateOrderRequest.builder()
                    .customerName("Jane Doe")
                    .customerEmail("jane@example.com")
                    .totalAmount(new BigDecimal("120.00"))
                    .metadata("{\"note\":\"gift\"}")
                    .build();

            OrderEntity entity = orderMapper.toEntity(request);

            assertThat(entity).isNotNull();
            assertThat(entity.getCustomerName()).isEqualTo("Jane Doe");
            assertThat(entity.getCustomerEmail()).isEqualTo("jane@example.com");
            assertThat(entity.getTotalAmount()).isEqualTo(new BigDecimal("120.00"));
            assertThat(entity.getMetadata()).isEqualTo("{\"note\":\"gift\"}");
            assertThat(entity.getId()).isNull();
            assertThat(entity.getStatus()).isNull();
            assertThat(entity.getPaymentTransactionId()).isNull();
            assertThat(entity.getCreatedAt()).isNull();
        }

        @Test
        @DisplayName("Given null CreateOrderRequest when toEntity then return null")
        void givenNullRequest_whenToEntity_thenReturnNull() {
            assertThat(orderMapper.toEntity(null)).isNull();
        }

        @Test
        @DisplayName("Given OrderEntity when toResponse then map all fields to OrderResponse")
        void givenOrderEntity_whenToResponse_thenMapAllFields() {
            LocalDateTime now = LocalDateTime.now();
            OrderEntity entity = OrderEntity.builder()
                    .id(101L)
                    .customerName("Jane Doe")
                    .customerEmail("jane@example.com")
                    .totalAmount(new BigDecimal("120.00"))
                    .status(OrderStatus.PAID)
                    .metadata("{\"note\":\"gift\"}")
                    .paymentTransactionId("TXN-998877")
                    .createdAt(now)
                    .build();

            OrderResponse response = orderMapper.toResponse(entity);

            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(101L);
            assertThat(response.getCustomerName()).isEqualTo("Jane Doe");
            assertThat(response.getCustomerEmail()).isEqualTo("jane@example.com");
            assertThat(response.getTotalAmount()).isEqualTo(new BigDecimal("120.00"));
            assertThat(response.getStatus()).isEqualTo(OrderStatus.PAID);
            assertThat(response.getMetadata()).isEqualTo("{\"note\":\"gift\"}");
            assertThat(response.getPaymentTransactionId()).isEqualTo("TXN-998877");
            assertThat(response.getCreatedAt()).isEqualTo(now);
        }

        @Test
        @DisplayName("Given null OrderEntity when toResponse then return null")
        void givenNullEntity_whenToResponse_thenReturnNull() {
            assertThat(orderMapper.toResponse(null)).isNull();
        }

        @Test
        @DisplayName("Given list of OrderEntity when toResponseList then map all entities")
        void givenEntityList_whenToResponseList_thenMapList() {
            OrderEntity entity1 = OrderEntity.builder().id(1L).customerEmail("e1@test.com").build();
            OrderEntity entity2 = OrderEntity.builder().id(2L).customerEmail("e2@test.com").build();

            List<OrderResponse> responses = orderMapper.toResponseList(Arrays.asList(entity1, entity2));

            assertThat(responses).hasSize(2);
            assertThat(responses.get(0).getId()).isEqualTo(1L);
            assertThat(responses.get(1).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("Given null list when toResponseList then return null")
        void givenNullList_whenToResponseList_thenReturnNull() {
            assertThat(orderMapper.toResponseList(null)).isNull();
        }
    }

    @Nested
    @DisplayName("DTO Structures Tests")
    class DtoStructuresTests {

        @Test
        @DisplayName("Verify CreateOrderRequest getters, setters, equals, hashCode, and toString")
        void verifyCreateOrderRequest() {
            CreateOrderRequest req1 = new CreateOrderRequest("John", "john@test.com", BigDecimal.TEN, "{}");
            CreateOrderRequest req2 = CreateOrderRequest.builder()
                    .customerName("John")
                    .customerEmail("john@test.com")
                    .totalAmount(BigDecimal.TEN)
                    .metadata("{}")
                    .build();

            assertThat(req1).isEqualTo(req2);
            assertThat(req1.hashCode()).isEqualTo(req2.hashCode());
            assertThat(req1.toString()).contains("customerName=John");
        }

        @Test
        @DisplayName("Verify PaymentRequest and PaymentResponse builders and getters")
        void verifyPaymentDtos() {
            PaymentRequest request = PaymentRequest.builder()
                    .orderId(1L)
                    .amount(BigDecimal.valueOf(50))
                    .customerEmail("pay@test.com")
                    .currency("USD")
                    .build();

            PaymentRequest request2 = new PaymentRequest(1L, BigDecimal.valueOf(50), "pay@test.com", "USD");
            assertThat(request).isEqualTo(request2);
            assertThat(request.getOrderId()).isEqualTo(1L);
            assertThat(request.getAmount()).isEqualTo(BigDecimal.valueOf(50));
            assertThat(request.getCustomerEmail()).isEqualTo("pay@test.com");
            assertThat(request.getCurrency()).isEqualTo("USD");

            PaymentResponse response = PaymentResponse.builder()
                    .transactionId("TXN-123")
                    .status("SUCCESS")
                    .message("OK")
                    .orderId(1L)
                    .build();

            PaymentResponse response2 = new PaymentResponse("TXN-123", "SUCCESS", "OK", 1L);
            assertThat(response).isEqualTo(response2);
            assertThat(response.getTransactionId()).isEqualTo("TXN-123");
            assertThat(response.getStatus()).isEqualTo("SUCCESS");
            assertThat(response.getMessage()).isEqualTo("OK");
            assertThat(response.getOrderId()).isEqualTo(1L);
        }
    }
}
