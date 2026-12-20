package com.example.ecommerce.order_service.dto;

import com.example.ecommerce.order_service.entity.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;
@Data
public class OrderRequestDto {
    @Schema(description = "Order ID", example = "20", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    @Schema(description = "Products and quantities in the order")
    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderRequestItemDto> items;
    @Schema(description = "Calculated total price", example = "1599.98", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalPrice;
    @Schema(description = "Delivery address ID", example = "9", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Address ID is required")
    @Positive(message = "Address ID must be positive")
    private Long addressId;
    @Schema(description = "User ID", example = "7", accessMode = Schema.AccessMode.READ_ONLY)
    private Long userId;
    @Schema(description = "Current order status", example = "PENDING", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderStatus orderStatus;
}
