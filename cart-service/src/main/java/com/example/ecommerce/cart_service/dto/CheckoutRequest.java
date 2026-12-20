package com.example.ecommerce.cart_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CheckoutRequest(
        @NotNull(message = "Address ID is required")
        @Positive(message = "Address ID must be positive")
        @Schema(description = "Delivery address ID", example = "9", requiredMode = Schema.RequiredMode.REQUIRED)
        Long addressId
) {
}
