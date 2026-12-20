package com.example.ecommerce.user_service.dto;

import com.example.ecommerce.user_service.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponse(
        @Schema(description = "User ID", example = "7") Long id,
        @Schema(description = "User's display name", example = "John Doe") String name,
        @Schema(description = "User's email address", example = "john@example.com") String email,
        @Schema(description = "User role", example = "CUSTOMER") Role role) {
}
