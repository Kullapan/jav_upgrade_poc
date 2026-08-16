package com.example.orderms.controller;

import com.example.orderms.dto.CreateOrderRequest;
import com.example.orderms.dto.OrderResponse;
import com.example.orderms.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Breaking Point 4: Parameter Name Reflection & Path Matching.
 * Omitting explicit `name` or `value` attributes in @PathVariable and @RequestParam
 * breaks in Spring Framework 6.0 / Spring Boot 3 unless compiled with javac `-parameters` flag.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/public/ping")
    public Map<String, Object> ping() {
        return Collections.singletonMap("status", "UP");
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    /**
     * Parameter name reflection test: @PathVariable Long id (no explicit name attribute)
     */
    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    /**
     * Parameter name reflection test: @RequestParam String status, @RequestParam String email (no explicit name attributes)
     */
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String email) {
        return ResponseEntity.ok(orderService.getOrders(status, email));
    }

    /**
     * Trigger endpoint calling payment gateway via PaymentGatewayClient
     */
    @PostMapping("/orders/{id}/pay")
    public ResponseEntity<OrderResponse> payOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.payOrder(id));
    }
}
