package com.example.orderms.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OrderEntity Unit Tests")
class OrderEntityTest {

    @Test
    @DisplayName("Given OrderEntity with null status when onCreate then set createdAt and default status to CREATED")
    void givenNullStatus_whenOnCreate_thenSetDefaults() {
        // Arrange
        OrderEntity entity = new OrderEntity();
        entity.setCustomerName("Alice");
        entity.setCustomerEmail("alice@example.com");
        entity.setTotalAmount(new BigDecimal("100.00"));

        // Act
        entity.onCreate();

        // Assert
        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getStatus()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    @DisplayName("Given OrderEntity with existing status when onCreate then preserve existing status")
    void givenExistingStatus_whenOnCreate_thenPreserveStatus() {
        // Arrange
        OrderEntity entity = OrderEntity.builder()
                .customerName("Bob")
                .customerEmail("bob@example.com")
                .totalAmount(new BigDecimal("50.00"))
                .status(OrderStatus.PAID)
                .build();

        // Act
        entity.onCreate();

        // Assert
        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    @DisplayName("Given all arguments builder when constructed then verify all getters and setters")
    void givenBuilder_whenConstructed_thenVerifyFields() {
        LocalDateTime now = LocalDateTime.now();
        OrderEntity entity = OrderEntity.builder()
                .id(10L)
                .customerName("Charlie")
                .customerEmail("charlie@example.com")
                .totalAmount(new BigDecimal("250.50"))
                .status(OrderStatus.PENDING_PAYMENT)
                .metadata("{\"discount\":\"10%\"}")
                .paymentTransactionId("TXN-12345")
                .createdAt(now)
                .build();

        assertThat(entity.getId()).isEqualTo(10L);
        assertThat(entity.getCustomerName()).isEqualTo("Charlie");
        assertThat(entity.getCustomerEmail()).isEqualTo("charlie@example.com");
        assertThat(entity.getTotalAmount()).isEqualTo(new BigDecimal("250.50"));
        assertThat(entity.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(entity.getMetadata()).isEqualTo("{\"discount\":\"10%\"}");
        assertThat(entity.getPaymentTransactionId()).isEqualTo("TXN-12345");
        assertThat(entity.getCreatedAt()).isEqualTo(now);

        // Setter verification
        entity.setId(20L);
        entity.setStatus(OrderStatus.CANCELLED);
        assertThat(entity.getId()).isEqualTo(20L);
        assertThat(entity.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Given OrderStatus enum when values queried then contain all defined statuses")
    void givenOrderStatusEnum_whenValuesQueried_thenContainAllStatuses() {
        assertThat(OrderStatus.values()).containsExactly(
                OrderStatus.CREATED,
                OrderStatus.PENDING_PAYMENT,
                OrderStatus.PAID,
                OrderStatus.CANCELLED
        );
        assertThat(OrderStatus.valueOf("CREATED")).isEqualTo(OrderStatus.CREATED);
    }
}
