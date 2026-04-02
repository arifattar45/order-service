package com.example.demo.client;


import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.dto.CartItemDTO;

@FeignClient(name = "cart-service", url = "http://localhost:8082")
public interface CartClient {

    @GetMapping("/cart/{userId}")
    List<CartItemDTO> getCartItems(@PathVariable Long userId);

    @DeleteMapping("/cart/clear/{userId}")
    void clearCart(@PathVariable Long userId);
}
