package com.cart_service.controller;


import com.cart_service.dto.AddToCartRequest;
import com.cart_service.entity.Cart;
import com.cart_service.repository.CartRepository;
import com.cart_service.service.CartService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartRepository cartRepository;

    private final CartService cartService;

    public CartController(CartRepository cartRepository, CartService cartService) {
        this.cartRepository = cartRepository;
        this.cartService = cartService;
    }

    //http://localhost:8083/api/v1/cart/add

    @PostMapping("/add")
    public ResponseEntity<String> addToCart(
            @RequestHeader(value = "X-CART-ID", required = false) String uuid,
            @RequestBody AddToCartRequest request
    ) {

        Cart cart = cartService.addToCart(uuid, request);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-CART-ID", cart.getUuid());

        return ResponseEntity.ok()
                .headers(headers)
                .body("Product added to cart");
    }


    // ✅ 2. Get Cart (USED BY ORDER SERVICE)
    @GetMapping("/{uuid}")
    public Cart getCartByUuid(@PathVariable String uuid) {
        return cartRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
    }

    // ✅ 3. Clear Cart (USED BY ORDER SERVICE)
    @DeleteMapping("/{uuid}/clear")
    public void clearCart(@PathVariable String uuid){
        Cart cart=cartRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Cart Not found"));
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}