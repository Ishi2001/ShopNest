package com.example.ecommerce.user_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(description = "Registered email address", example = "john@example.com") String email,
        @Schema(description = "Account password", example = "password123", format = "password") String password) {
}
