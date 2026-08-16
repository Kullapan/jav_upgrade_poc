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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final PaymentGatewayClient paymentGatewayClient;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating new order for customer: {}", request.getCustomerEmail());
        OrderEntity entity = orderMapper.toEntity(request);
        entity.setStatus(OrderStatus.CREATED);
        OrderEntity saved = orderRepository.save(entity);
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        log.info("Fetching order by ID: {}", id);
        OrderEntity entity = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));
        return orderMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(String status, String email) {
        log.info("Searching orders by status: {} and email: {}", status, email);
        OrderStatus orderStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                orderStatus = OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid order status provided: {}", status);
            }
        }
        List<OrderEntity> orders = orderRepository.searchOrders(orderStatus, email);
        return orderMapper.toResponseList(orders);
    }

    @Override
    @Transactional
    public OrderResponse payOrder(Long id) {
        log.info("Initiating payment for order ID: {}", id);
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));

        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("Order " + id + " is already paid");
        }

        order.setStatus(OrderStatus.PENDING_PAYMENT);
        orderRepository.save(order);

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .orderId(order.getId())
                .amount(order.getTotalAmount())
                .customerEmail(order.getCustomerEmail())
                .currency("USD")
                .build();

        PaymentResponse paymentResponse = paymentGatewayClient.processPayment(paymentRequest);

        order.setStatus(OrderStatus.PAID);
        order.setPaymentTransactionId(paymentResponse.getTransactionId());
        OrderEntity updatedOrder = orderRepository.save(order);

        return orderMapper.toResponse(updatedOrder);
    }
}
