package com.payment_service.service;

import com.payment_service.client.OrderFeignClient;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class PaymentService {

    @Value("${stripe.secret.key}")
    private String secretKey;

    @Value("${stripe.success.url}")
    private String successUrl;

    @Value("${stripe.cancel.url}")
    private String cancelUrl;

    private final OrderFeignClient orderFeignClient;

    public PaymentService(OrderFeignClient orderFeignClient) {
        this.orderFeignClient = orderFeignClient;
    }

    // ✅ Create session from Order Service
    public String createSessionFromOrder(Long orderId) {

        Stripe.apiKey = secretKey;

        // 🔥 Fetch order from Order Service
        Map<String, Object> order = orderFeignClient.getOrderById(orderId);

        BigDecimal amount = new BigDecimal(order.get("amount").toString());

        SessionCreateParams params =
                SessionCreateParams.builder()
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setSuccessUrl(successUrl + "?orderId=" + orderId)
                        .setCancelUrl(cancelUrl)
                        .addLineItem(
                                SessionCreateParams.LineItem.builder()
                                        .setQuantity(1L)
                                        .setPriceData(
                                                SessionCreateParams.LineItem.PriceData.builder()
                                                        .setCurrency("USD")
                                                        .setUnitAmount(amount.multiply(BigDecimal.valueOf(100)).longValue())
                                                        .setProductData(
                                                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                        .setName("Order #" + orderId)
                                                                        .build()
                                                        )
                                                        .build()
                                        )
                                        .build()
                        )
                        .build();

        try {
            Session session = Session.create(params);
            return session.getUrl();
        } catch (Exception e) {
            throw new RuntimeException("Stripe error", e);
        }
    }

    // ✅ Call Order Service to mark PAID
    public void markOrderAsPaid(Long orderId) {
        orderFeignClient.markOrderPaid(orderId);
    }
}