package com.example.ecommerce.payment_service.dto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderResponse(
        @Schema(description = "Order ID", example = "20") Long id,
        @Schema(description = "User ID", example = "7") Long userId,
        @Schema(description = "Delivery address ID", example = "9") Long addressId,
        @Schema(description = "Total order price", example = "1599.98") BigDecimal totalPrice,
        @Schema(description = "Current order status", example = "PENDING") String orderStatus,
        @Schema(description = "Items in the order") List<OrderItemResponse> items) {
}
