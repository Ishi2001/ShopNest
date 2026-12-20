package com.example.ecommerce.cart_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProductResponse(
        @Schema(description = "Product ID", example = "7") Long id,
        @Schema(description = "Product name", example = "Smart TV") String name,
        @Schema(description = "Product price", example = "799.99") Double price,
        @Schema(description = "Available stock", example = "25") Integer stock) {
}
