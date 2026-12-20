package com.example.ecommerce.inventory_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequestDto {
    @Schema(description = "Products and quantities to update in inventory")
    private List<OrderRequestItemDto> items;
}
