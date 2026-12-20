package com.example.ecommerce.cart_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderResponse(
        @Schema(description = "Order ID", example = "20") Long id,
        @Schema(description = "Delivery address ID", example = "9") Long addressId,
        @Schema(description = "Total order price", example = "1599.98") Double totalPrice,
        @Schema(description = "Current order status", example = "PENDING") String orderStatus) {
}
