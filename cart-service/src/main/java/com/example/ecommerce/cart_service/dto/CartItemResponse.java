package com.example.ecommerce.cart_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CartItemResponse(
        @Schema(description = "Cart item ID", example = "18") Long id,
        @Schema(description = "Product ID", example = "7") Long productId,
        @Schema(description = "Quantity currently in the cart", example = "2") Integer quantity) {
}
