package com.example.ecommerce.payment_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record InventoryRestoreRequest(
        @Schema(description = "Products and quantities to return to inventory")
        List<InventoryRestoreItem> items) {
}
