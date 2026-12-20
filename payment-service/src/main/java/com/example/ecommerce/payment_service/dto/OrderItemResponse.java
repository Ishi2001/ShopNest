package com.example.ecommerce.payment_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record OrderItemResponse(
        @Schema(description = "Order item ID", example = "31") Long id,
        @Schema(description = "Product ID", example = "7") Long productId,
        @Schema(description = "Quantity ordered", example = "2") Integer quantity) {
}
