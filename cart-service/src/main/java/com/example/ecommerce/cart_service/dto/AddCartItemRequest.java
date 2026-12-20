package com.example.ecommerce.cart_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddCartItemRequest(
        @NotNull(message = "Product ID is required")
        @Positive(message = "Product ID must be positive")
        @Schema(description = "Product to add to the cart", example = "7", requiredMode = Schema.RequiredMode.REQUIRED)
        Long productId,
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        @Schema(description = "Number of units", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer quantity
) {
}
