package com.example.ecommerce.payment_service.controller;

import com.example.ecommerce.payment_service.dto.PaymentResponse;
import com.example.ecommerce.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/core")
@Tag(name = "Payments", description = "Payment creation and status management APIs")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}")
    @Operation(summary = "Create payment", description = "Creates a pending payment for a pending order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment created successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Payment cannot be created for this order")
    })
    public ResponseEntity<PaymentResponse> createPayment(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId) {
        return ResponseEntity.ok(
                paymentService.createPayment(userId, orderId)
        );
    }

    @GetMapping("/{paymentId}")
    @Operation(summary = "Get payment", description = "Returns one payment belonging to the authenticated user.")
    public ResponseEntity<PaymentResponse> getPayment(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long paymentId) {
        return ResponseEntity.ok(
                paymentService.getPayment(userId, paymentId)
        );
    }
    @PutMapping("/{paymentId}/complete")
    @Operation(summary = "Complete payment", description = "Marks a pending payment as paid and confirms the order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment completed successfully"),
            @ApiResponse(responseCode = "409", description = "Payment is not pending")
    })
    public ResponseEntity<PaymentResponse> completePayment(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.completePayment(userId, paymentId)
        );
    }
    @PutMapping("/{paymentId}/fail")
    @Operation(summary = "Fail payment", description = "Marks a pending payment as failed, cancels the order, and restores inventory.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment marked as failed"),
            @ApiResponse(responseCode = "409", description = "Payment is not pending")
    })
    public ResponseEntity<PaymentResponse> failedPayment(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.failedPayment(userId, paymentId)
        );
    }
}
