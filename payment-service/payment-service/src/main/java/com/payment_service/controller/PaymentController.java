package com.payment_service.controller;

import com.payment_service.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // ✅ NEW: Create checkout session using orderId
    @GetMapping("/checkout/{orderId}")
    public ResponseEntity<?> createCheckout(@PathVariable Long orderId) {

        String paymentUrl = paymentService.createSessionFromOrder(orderId);

        return ResponseEntity.ok(Map.of(
                "paymentUrl", paymentUrl
        ));
    }

    // ✅ Payment success callback
    @GetMapping("/success")
    public String paymentSuccess(@RequestParam Long orderId) {

        paymentService.markOrderAsPaid(orderId);

        return "Payment Successful for OrderId : " + orderId;
    }
}