package com.example.ecommerce.cart_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record OrderItemRequest(
        @Schema(description = "Product ID", example = "7") Long productId,
        @Schema(description = "Quantity ordered", example = "2") Integer quantity) {
}
