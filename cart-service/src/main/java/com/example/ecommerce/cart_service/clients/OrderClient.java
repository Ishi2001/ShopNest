package com.example.ecommerce.cart_service.clients;

import com.example.ecommerce.cart_service.dto.OrderRequest;
import com.example.ecommerce.cart_service.dto.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
        name = "order-service",
        path = "/orders/core"
)
public interface OrderClient {

    @PostMapping("/create-order")
    OrderResponse createOrder(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody OrderRequest request
    );
}
