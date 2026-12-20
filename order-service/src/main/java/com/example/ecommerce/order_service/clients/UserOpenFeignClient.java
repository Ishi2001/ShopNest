package com.example.ecommerce.order_service.clients;

import com.example.ecommerce.order_service.dto.AddressResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "user-service", path = "/users/me/addresses")
public interface UserOpenFeignClient {
    @GetMapping("/{addressId}")
    AddressResponse getAddress(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId
    );
}
