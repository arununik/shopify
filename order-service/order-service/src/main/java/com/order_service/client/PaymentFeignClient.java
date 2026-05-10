package com.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "payment-service", url = "http://localhost:8085")
public interface PaymentFeignClient {

    @PostMapping("/api/v1/payment/create-session")
    Map<String, String> createPayment(@RequestBody Map<String, Object> request);
}