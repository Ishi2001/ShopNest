package com.example.ecommerce.user_service.controller;

import com.example.ecommerce.user_service.dto.AddressRequest;
import com.example.ecommerce.user_service.dto.AddressResponse;
import com.example.ecommerce.user_service.service.AddressService;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/me/addresses")
@RequiredArgsConstructor
@Tag(name = "Addresses", description = "Authenticated user address APIs")
@SecurityRequirement(name = "bearerAuth")
public class AddressController {
    private final AddressService addressService;

    @GetMapping
    @Operation(summary = "Get all addresses", description = "Returns all saved addresses for the authenticated user.")
    public ResponseEntity<List<AddressResponse>> getAddresses(
            @Parameter(description = "Authenticated user ID", required = true, example = "7")
            @RequestHeader("X-User-Id") Long userId) {

        return ResponseEntity.ok(
                addressService.getAddresses(userId)
        );
    }

    @PostMapping
    @Operation(summary = "Create an address", description = "Adds a new address for the authenticated user.")
    public ResponseEntity<AddressResponse> createAddress(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody AddressRequest request) {

        return ResponseEntity.ok(
                addressService.createAddress(userId, request)
        );
    }

    @PutMapping("/{addressId}")
    @Operation(summary = "Update an address", description = "Updates an address belonging to the authenticated user.")
    public ResponseEntity<AddressResponse> updateAddress(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId,
            @RequestBody AddressRequest request) {

        return ResponseEntity.ok(
                addressService.updateAddress(userId, addressId, request)
        );
    }

    @DeleteMapping("/{addressId}")
    @Operation(summary = "Delete an address", description = "Deletes an address belonging to the authenticated user.")
    public ResponseEntity<Void> deleteAddress(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId) {
        addressService.deleteAddress(userId, addressId);
        return ResponseEntity.noContent().build();

    }
    @GetMapping("/{addressId}")
    @Operation(summary = "Get one address", description = "Returns one address belonging to the authenticated user.")
    public ResponseEntity<AddressResponse> getAddress(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId) {

        return ResponseEntity.ok(
                addressService.getAddress(userId, addressId)
        );
    }
}
