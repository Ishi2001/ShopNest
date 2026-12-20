package com.example.ecommerce.cart_service.controller;

import com.example.ecommerce.cart_service.dto.AddCartItemRequest;
import com.example.ecommerce.cart_service.dto.CartItemResponse;
import com.example.ecommerce.cart_service.dto.CheckoutRequest;
import com.example.ecommerce.cart_service.dto.OrderResponse;
import com.example.ecommerce.cart_service.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart and checkout APIs")
@SecurityRequirement(name = "bearerAuth")
public class CartController {
    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get cart", description = "Returns all cart items for the authenticated user.")
    public ResponseEntity<List<CartItemResponse>> getCart(
            @Parameter(description = "Authenticated user ID", example = "7", required = true)
            @RequestHeader("X-User-Id") Long userId) {

        return ResponseEntity.ok(
                cartService.getCart(userId)
        );
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart", description = "Adds a product to the cart or increases its existing quantity.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity or request")
    })
    public ResponseEntity<CartItemResponse> addItem(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody AddCartItemRequest request) {

        return ResponseEntity.ok(
                cartService.addItem(userId, request)
        );
    }
    @PutMapping("/items/{productId}")
    @Operation(summary = "Update cart item", description = "Replaces the quantity of a product in the cart.")
    public ResponseEntity<CartItemResponse> updateItem(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId,
            @Valid @RequestBody AddCartItemRequest request) {

        return ResponseEntity.ok(
                cartService.updateItem(
                        userId,
                        productId,
                        request.quantity()
                )
        );
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove cart item", description = "Removes one product from the authenticated user's cart.")
    public ResponseEntity<Void> deleteItem(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId) {

        cartService.deleteItem(userId, productId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Clear cart", description = "Removes all items from the authenticated user's cart.")
    public ResponseEntity<Void> clearCart(
            @RequestHeader("X-User-Id") Long userId) {

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }
    @PostMapping("/checkout")
    @Operation(summary = "Checkout cart", description = "Creates a pending order from the current cart without clearing it.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pending order created"),
            @ApiResponse(responseCode = "409", description = "Cart is empty or checkout cannot be completed")
    })
    public ResponseEntity<OrderResponse> checkout(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CheckoutRequest request) {

        return ResponseEntity.ok(
                cartService.checkout(
                        userId,
                        request.addressId()
                )
        );
    }

}
