package com.order_service.service;

import com.order_service.client.CartFeignClinet;
import com.order_service.dto.CartDto;
import com.order_service.dto.CartItemDto;
import com.order_service.entity.Order;
import com.order_service.entity.OrderItem;
import com.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class OrderService {

    private final CartFeignClinet cartFeignClinet;
    private final OrderRepository orderRepository;

    public OrderService(CartFeignClinet cartFeignClinet,
                        OrderRepository orderRepository) {
        this.cartFeignClinet = cartFeignClinet;
        this.orderRepository = orderRepository;
    }

    // ✅ Place Order (NO payment integration here)
    public Map<String, Object> placeOrder(String uuid){

        // 1. Fetch cart
        CartDto cartDto = cartFeignClinet.getCart(uuid);

        if(cartDto == null || cartDto.getItems().isEmpty()){
            throw new RuntimeException("Cart is empty");
        }

        // 2. Create Order
        Order order = new Order();
        order.setCartUuid(uuid);
        order.setUserId(cartDto.getUserId());
        order.setStatus("CREATED");

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        // 3. Convert Cart → Order Items
        for(CartItemDto cartItemDto : cartDto.getItems()){

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(cartItemDto.getProductId());
            orderItem.setBrandId(cartItemDto.getBrandId());
            orderItem.setQuantity(cartItemDto.getQuantity());
            orderItem.setPrice(cartItemDto.getPrice());
            orderItem.setOrder(order);

            orderItems.add(orderItem);

            total = total.add(
                    cartItemDto.getPrice()
                            .multiply(BigDecimal.valueOf(cartItemDto.getQuantity()))
            );
        }

        // 4. Set items & total
        order.setItems(orderItems);
        order.setTotalAmount(total);

        // 5. Save Order
        Order savedOrder = orderRepository.save(order);

        // ✅ OPTIONAL: Clear cart after placing order
        // cartFeignClinet.clearCart(uuid);

        // 6. Return response (NO payment URL)
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", savedOrder.getId());
        result.put("totalAmount", savedOrder.getTotalAmount());
        result.put("status", savedOrder.getStatus());

        return result;
    }
}