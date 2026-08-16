package com.example.orderms.service;

import com.example.orderms.client.PaymentGatewayClient;
import com.example.orderms.domain.OrderEntity;
import com.example.orderms.domain.OrderStatus;
import com.example.orderms.dto.CreateOrderRequest;
import com.example.orderms.dto.OrderResponse;
import com.example.orderms.dto.PaymentRequest;
import com.example.orderms.dto.PaymentResponse;
import com.example.orderms.mapper.OrderMapper;
import com.example.orderms.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderServiceImpl Unit Tests")
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private PaymentGatewayClient paymentGatewayClient;

    @InjectMocks
    private OrderServiceImpl sut;

    @Captor
    private ArgumentCaptor<PaymentRequest> paymentRequestCaptor;

    @Captor
    private ArgumentCaptor<OrderEntity> orderEntityCaptor;

    @Nested
    @DisplayName("createOrder Method Tests")
    class CreateOrderTests {

        @Test
        @DisplayName("Given valid CreateOrderRequest when createOrder then persist entity with CREATED status and return OrderResponse")
        void givenValidCreateOrderRequest_whenCreateOrder_thenReturnSavedOrderResponse() {
            // Arrange
            CreateOrderRequest request = CreateOrderRequest.builder()
                    .customerName("John Doe")
                    .customerEmail("john@example.com")
                    .totalAmount(new BigDecimal("199.99"))
                    .metadata("{\"tier\":\"STANDARD\"}")
                    .build();

            OrderEntity initialEntity = OrderEntity.builder()
                    .customerName("John Doe")
                    .customerEmail("john@example.com")
                    .totalAmount(new BigDecimal("199.99"))
                    .metadata("{\"tier\":\"STANDARD\"}")
                    .build();

            OrderEntity savedEntity = OrderEntity.builder()
                    .id(1L)
                    .customerName("John Doe")
                    .customerEmail("john@example.com")
                    .totalAmount(new BigDecimal("199.99"))
                    .status(OrderStatus.CREATED)
                    .metadata("{\"tier\":\"STANDARD\"}")
                    .createdAt(LocalDateTime.now())
                    .build();

            OrderResponse expectedResponse = OrderResponse.builder()
                    .id(1L)
                    .customerName("John Doe")
                    .customerEmail("john@example.com")
                    .totalAmount(new BigDecimal("199.99"))
                    .status(OrderStatus.CREATED)
                    .metadata("{\"tier\":\"STANDARD\"}")
                    .createdAt(savedEntity.getCreatedAt())
                    .build();

            given(orderMapper.toEntity(request)).willReturn(initialEntity);
            given(orderRepository.save(initialEntity)).willReturn(savedEntity);
            given(orderMapper.toResponse(savedEntity)).willReturn(expectedResponse);

            // Act
            OrderResponse actualResponse = sut.createOrder(request);

            // Assert
            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse.getId()).isEqualTo(1L);
            assertThat(actualResponse.getStatus()).isEqualTo(OrderStatus.CREATED);
            assertThat(initialEntity.getStatus()).isEqualTo(OrderStatus.CREATED);

            then(orderMapper).should(times(1)).toEntity(request);
            then(orderRepository).should(times(1)).save(initialEntity);
            then(orderMapper).should(times(1)).toResponse(savedEntity);
        }
    }

    @Nested
    @DisplayName("getOrderById Method Tests")
    class GetOrderByIdTests {

        @Test
        @DisplayName("Given existing order ID when getOrderById then return OrderResponse")
        void givenExistingOrderId_whenGetOrderById_thenReturnOrderResponse() {
            // Arrange
            Long orderId = 1L;
            OrderEntity foundEntity = OrderEntity.builder()
                    .id(orderId)
                    .customerName("Alice")
                    .customerEmail("alice@example.com")
                    .totalAmount(new BigDecimal("50.00"))
                    .status(OrderStatus.CREATED)
                    .build();

            OrderResponse response = OrderResponse.builder()
                    .id(orderId)
                    .customerName("Alice")
                    .customerEmail("alice@example.com")
                    .totalAmount(new BigDecimal("50.00"))
                    .status(OrderStatus.CREATED)
                    .build();

            given(orderRepository.findById(orderId)).willReturn(Optional.of(foundEntity));
            given(orderMapper.toResponse(foundEntity)).willReturn(response);

            // Act
            OrderResponse actual = sut.getOrderById(orderId);

            // Assert
            assertThat(actual).isNotNull();
            assertThat(actual.getId()).isEqualTo(orderId);
            assertThat(actual.getCustomerName()).isEqualTo("Alice");

            then(orderRepository).should(times(1)).findById(orderId);
            then(orderMapper).should(times(1)).toResponse(foundEntity);
        }

        @Test
        @DisplayName("Given non-existing order ID when getOrderById then throw RuntimeException")
        void givenNonExistingOrderId_whenGetOrderById_thenThrowRuntimeException() {
            // Arrange
            Long orderId = 999L;
            given(orderRepository.findById(orderId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> sut.getOrderById(orderId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Order not found with ID: " + orderId);

            then(orderRepository).should(times(1)).findById(orderId);
            then(orderMapper).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("getOrders Method Tests")
    class GetOrdersTests {

        @Test
        @DisplayName("Given valid status uppercase and email when getOrders then search repository with parsed status")
        void givenStatusAndEmail_whenGetOrders_thenReturnMatchingOrders() {
            // Arrange
            String status = "CREATED";
            String email = "john@example.com";
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .customerEmail(email)
                    .status(OrderStatus.CREATED)
                    .build();
            List<OrderEntity> entities = Collections.singletonList(entity);
            OrderResponse response = OrderResponse.builder()
                    .id(1L)
                    .customerEmail(email)
                    .status(OrderStatus.CREATED)
                    .build();
            List<OrderResponse> responses = Collections.singletonList(response);

            given(orderRepository.searchOrders(OrderStatus.CREATED, email)).willReturn(entities);
            given(orderMapper.toResponseList(entities)).willReturn(responses);

            // Act
            List<OrderResponse> result = sut.getOrders(status, email);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCustomerEmail()).isEqualTo(email);
            then(orderRepository).should(times(1)).searchOrders(OrderStatus.CREATED, email);
        }

        @Test
        @DisplayName("Given valid lowercase status string when getOrders then parse case-insensitively and search")
        void givenLowercaseStatus_whenGetOrders_thenConvertEnumAndSearch() {
            // Arrange
            String status = "paid";
            String email = "test@example.com";
            given(orderRepository.searchOrders(OrderStatus.PAID, email)).willReturn(Collections.emptyList());
            given(orderMapper.toResponseList(Collections.emptyList())).willReturn(Collections.emptyList());

            // Act
            List<OrderResponse> result = sut.getOrders(status, email);

            // Assert
            assertThat(result).isEmpty();
            then(orderRepository).should(times(1)).searchOrders(OrderStatus.PAID, email);
        }

        @Test
        @DisplayName("Given invalid status string when getOrders then search with null status gracefully")
        void givenInvalidStatusString_whenGetOrders_thenSearchWithNullStatus() {
            // Arrange
            String invalidStatus = "NON_EXISTENT_STATUS";
            String email = "test@example.com";
            given(orderRepository.searchOrders(null, email)).willReturn(Collections.emptyList());
            given(orderMapper.toResponseList(Collections.emptyList())).willReturn(Collections.emptyList());

            // Act
            List<OrderResponse> result = sut.getOrders(invalidStatus, email);

            // Assert
            assertThat(result).isEmpty();
            then(orderRepository).should(times(1)).searchOrders(null, email);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"  ", "\t", "\n"})
        @DisplayName("Given null, empty or blank status when getOrders then search with null status")
        void givenNullOrBlankStatus_whenGetOrders_thenSearchWithNullStatus(String blankStatus) {
            // Arrange
            String email = "any@example.com";
            given(orderRepository.searchOrders(null, email)).willReturn(Collections.emptyList());
            given(orderMapper.toResponseList(Collections.emptyList())).willReturn(Collections.emptyList());

            // Act
            List<OrderResponse> result = sut.getOrders(blankStatus, email);

            // Assert
            assertThat(result).isEmpty();
            then(orderRepository).should(times(1)).searchOrders(null, email);
        }
    }

    @Nested
    @DisplayName("payOrder Method Tests")
    class PayOrderTests {

        @Test
        @DisplayName("Given existing CREATED order when payOrder then transition to PENDING_PAYMENT, invoke gateway, transition to PAID, and persist")
        void givenCreatedOrder_whenPayOrder_thenSetPendingCallGatewayAndSetPaid() {
            // Arrange
            Long orderId = 100L;
            OrderEntity order = OrderEntity.builder()
                    .id(orderId)
                    .customerName("Bob")
                    .customerEmail("bob@example.com")
                    .totalAmount(new BigDecimal("75.50"))
                    .status(OrderStatus.CREATED)
                    .build();

            PaymentResponse paymentResponse = PaymentResponse.builder()
                    .orderId(orderId)
                    .transactionId("TXN-ABC12345")
                    .status("SUCCESS")
                    .message("Payment processed successfully by external gateway")
                    .build();

            OrderResponse finalResponse = OrderResponse.builder()
                    .id(orderId)
                    .customerName("Bob")
                    .customerEmail("bob@example.com")
                    .totalAmount(new BigDecimal("75.50"))
                    .status(OrderStatus.PAID)
                    .paymentTransactionId("TXN-ABC12345")
                    .build();

            given(orderRepository.findById(orderId)).willReturn(Optional.of(order));
            given(orderRepository.save(any(OrderEntity.class))).willAnswer(invocation -> invocation.getArgument(0));
            given(paymentGatewayClient.processPayment(any(PaymentRequest.class))).willReturn(paymentResponse);
            given(orderMapper.toResponse(any(OrderEntity.class))).willReturn(finalResponse);

            // Act
            OrderResponse result = sut.payOrder(orderId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(OrderStatus.PAID);
            assertThat(result.getPaymentTransactionId()).isEqualTo("TXN-ABC12345");

            // Verify orderRepository.save was called twice (once for PENDING_PAYMENT, once for PAID)
            then(orderRepository).should(times(2)).save(order);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
            assertThat(order.getPaymentTransactionId()).isEqualTo("TXN-ABC12345");

            // Verify payment request dispatched to gateway
            then(paymentGatewayClient).should(times(1)).processPayment(paymentRequestCaptor.capture());
            PaymentRequest capturedPaymentRequest = paymentRequestCaptor.getValue();
            assertThat(capturedPaymentRequest.getOrderId()).isEqualTo(orderId);
            assertThat(capturedPaymentRequest.getAmount()).isEqualTo(new BigDecimal("75.50"));
            assertThat(capturedPaymentRequest.getCustomerEmail()).isEqualTo("bob@example.com");
            assertThat(capturedPaymentRequest.getCurrency()).isEqualTo("USD");
        }

        @Test
        @DisplayName("Given non-existent order when payOrder then throw RuntimeException")
        void givenNonExistentOrder_whenPayOrder_thenThrowRuntimeException() {
            // Arrange
            Long orderId = 404L;
            given(orderRepository.findById(orderId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> sut.payOrder(orderId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Order not found with ID: " + orderId);

            then(orderRepository).should(never()).save(any());
            then(paymentGatewayClient).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Given already PAID order when payOrder then throw IllegalStateException")
        void givenAlreadyPaidOrder_whenPayOrder_thenThrowIllegalStateException() {
            // Arrange
            Long orderId = 200L;
            OrderEntity alreadyPaidOrder = OrderEntity.builder()
                    .id(orderId)
                    .customerEmail("paid@example.com")
                    .status(OrderStatus.PAID)
                    .paymentTransactionId("TXN-EXISTING")
                    .build();

            given(orderRepository.findById(orderId)).willReturn(Optional.of(alreadyPaidOrder));

            // Act & Assert
            assertThatIllegalStateException()
                    .isThrownBy(() -> sut.payOrder(orderId))
                    .withMessage("Order " + orderId + " is already paid");

            then(orderRepository).should(never()).save(any());
            then(paymentGatewayClient).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Given payment gateway failure when payOrder then propagate RuntimeException")
        void givenPaymentGatewayFailure_whenPayOrder_thenPropagateException() {
            // Arrange
            Long orderId = 300L;
            OrderEntity order = OrderEntity.builder()
                    .id(orderId)
                    .customerEmail("fail@example.com")
                    .totalAmount(new BigDecimal("50.00"))
                    .status(OrderStatus.CREATED)
                    .build();

            given(orderRepository.findById(orderId)).willReturn(Optional.of(order));
            given(orderRepository.save(order)).willReturn(order);
            given(paymentGatewayClient.processPayment(any(PaymentRequest.class)))
                    .willThrow(new RuntimeException("Payment processing failed: Gateway unavailable"));

            // Act & Assert
            assertThatThrownBy(() -> sut.payOrder(orderId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Gateway unavailable");

            then(orderRepository).should(times(1)).save(order);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        }
    }
}
