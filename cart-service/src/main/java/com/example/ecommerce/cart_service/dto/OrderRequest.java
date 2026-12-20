package com.example.ecommerce.cart_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record OrderRequest(
        @Schema(description = "Delivery address ID", example = "9") Long addressId,
        @Schema(description = "Items included in the order") List<OrderItemRequest> items) {
}
