package com.example.ecommerce.user_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        @Schema(description = "JWT access token") String accessToken,
        @Schema(description = "Authenticated user ID", example = "7") Long userId,
        @Schema(description = "Authenticated user's role", example = "CUSTOMER") String role) {
}
