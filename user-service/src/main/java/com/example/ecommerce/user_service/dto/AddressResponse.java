package com.example.ecommerce.user_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AddressResponse(
        @Schema(description = "Address ID", example = "1") Long id,
        @Schema(example = "John Doe") String fullName,
        @Schema(example = "9876543210") String phone,
        @Schema(example = "Main Street") String line1,
        @Schema(example = "Apartment 2A") String line2,
        @Schema(example = "Delhi") String city,
        @Schema(example = "Delhi") String state,
        @Schema(example = "110001") String postalCode,
        @Schema(example = "India") String country,
        @Schema(description = "Whether this is the user's default address", example = "true") boolean defaultAddress) {
}
