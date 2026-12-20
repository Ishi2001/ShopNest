package com.example.ecommerce.inventory_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class OrderRequestItemDto {
    @Schema(description = "Product ID", example = "7", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "Quantity to reduce or restore", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantity;
}
