package com.example.ecommerce.payment_service.dto;

import com.example.ecommerce.payment_service.entity.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        @Schema(description = "Payment ID", example = "5") Long id,
        @Schema(description = "Related order ID", example = "20") Long orderId,
        @Schema(description = "User ID", example = "7") Long userId,
        @Schema(description = "Payment amount", example = "1599.98") BigDecimal amount,
        @Schema(description = "Payment status", example = "PENDING") PaymentStatus status,
        @Schema(description = "Fake provider payment reference", example = "FAKE-PAY-abc123") String providerPaymentId,
        @Schema(description = "Payment creation timestamp") Instant createdAt) {
}
