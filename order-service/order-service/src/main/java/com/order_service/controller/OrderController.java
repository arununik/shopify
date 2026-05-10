package com.order_service.controller;

import com.order_service.entity.Order;
import com.order_service.repository.OrderRepository;
import com.order_service.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/order")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public OrderController(OrderService orderService, OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    // ✅ Place Order (NO payment URL here)
    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(
            @RequestHeader("X-CART-ID") String uuid) {

        Map<String, Object> response = orderService.placeOrder(uuid);

        return ResponseEntity.ok(Map.of(
                "message", "Order created successfully",
                "orderId", response.get("orderId"),
                "totalAmount", response.get("totalAmount")
        ));
    }

    // ✅ NEW: Get Order Details (used by Payment Service)
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return ResponseEntity.ok(Map.of(
                "orderId", order.getId(),
                "amount", order.getTotalAmount()
        ));
    }

    // ✅ Mark order as PAID
    @PutMapping("/success/{orderId}")
    public ResponseEntity<String> markOrderPaid(@PathVariable Long orderId){

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus("PAID");
        orderRepository.save(order);

        return ResponseEntity.ok("Order marked as PAID");
    }
}