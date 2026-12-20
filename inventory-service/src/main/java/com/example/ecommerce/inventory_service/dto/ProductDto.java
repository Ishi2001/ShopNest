package com.example.ecommerce.inventory_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ProductDto {
    @Schema(description = "Product ID", example = "7")
    private Long id;

    @Schema(description = "Product name", example = "Smart TV")
    private String name;

    @Schema(description = "Product price", example = "799.99")
    private Double price;

    @Schema(description = "Available stock quantity", example = "25")
    private Integer stock;
}
