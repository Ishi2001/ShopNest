package com.example.ecommerce.cart_service.clients;

import com.example.ecommerce.cart_service.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "inventory-service",
        path = "/inventory"
)
public interface InventoryClient {
    @GetMapping("/products/{productId}")
    ProductResponse getProduct(@PathVariable Long productId);
}
