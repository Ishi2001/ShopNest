package com.example.ecommerce.payment_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record InventoryRestoreItem(
        @Schema(description = "Product ID", example = "7") Long productId,
        @Schema(description = "Quantity to restore", example = "2") Integer quantity) {
}
