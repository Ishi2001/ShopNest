package com.example.ecommerce.payment_service.clients;

import com.example.ecommerce.payment_service.dto.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "order-service", path = "/orders/core")
public interface OrderClient {
    @GetMapping("/{orderId}")
    OrderResponse getOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId
    );

    @PutMapping("/{orderId}/status")
    void updateOrderStatus(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId,
            @RequestParam("status") String status
    );
}
