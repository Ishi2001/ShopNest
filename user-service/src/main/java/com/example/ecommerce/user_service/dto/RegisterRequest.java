package com.example.ecommerce.user_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterRequest(
        @Schema(description = "User's display name", example = "John Doe") String name,
        @Schema(description = "Unique email address", example = "john@example.com") String email,
        @Schema(description = "Account password", example = "password123", format = "password") String password) {
}
