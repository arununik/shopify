package com.payment_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.Map;

@FeignClient(name = "order-service", url = "http://localhost:8084")
public interface OrderFeignClient {

    @GetMapping("/api/v1/order/{orderId}")
    Map<String, Object> getOrderById(@PathVariable Long orderId);

    @PutMapping("/api/v1/order/success/{orderId}")
    void markOrderPaid(@PathVariable Long orderId);
}
