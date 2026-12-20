package com.example.ecommerce.payment_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "cart-service", path = "/cart")
public interface CartClient {

    @DeleteMapping
    void clearCart(@RequestHeader("X-User-Id") Long userId);
}
