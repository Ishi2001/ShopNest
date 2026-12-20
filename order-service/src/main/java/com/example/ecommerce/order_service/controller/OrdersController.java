package com.example.ecommerce.order_service.controller;

import com.example.ecommerce.order_service.clients.InventoryOpenFeignClient;
import com.example.ecommerce.order_service.config.FeaturesEnableConfig;
import com.example.ecommerce.order_service.dto.OrderRequestDto;
import com.example.ecommerce.order_service.entity.OrderStatus;
import com.example.ecommerce.order_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/core")
@RequiredArgsConstructor
@RestController
@Slf4j
@Tag(name = "Orders", description = "Order creation, retrieval, and status management APIs")
@SecurityRequirement(name = "bearerAuth")
public class OrdersController {

    private final OrderService orderService;
    private final FeaturesEnableConfig featuresEnableConfig;

    @Value("${my.variable}")
    private String myVariable;


    @GetMapping("/helloOrders")
    @Operation(summary = "Check order service", description = "Returns a simple order-service response for service discovery testing.")
    public String helloOrders(){
        if(featuresEnableConfig.isUserTrackingEnabled()){
            return "User tracking enabled wohoo, my variable is: "+ myVariable;
        }
        else{
            return "User tracking enabled awww, my variable is: "+ myVariable;
        }
//
        // return "hello from order Service, my variable is: " + myVariable;
    }
    @PostMapping("/create-order")
    @Operation(summary = "Create an order", description = "Creates a new pending order for the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order request"),
            @ApiResponse(responseCode = "404", description = "Address or product not found")
    })
    public ResponseEntity<OrderRequestDto> createOrder(@RequestHeader("X-User-Id") Long userId,
                                                       @Valid @RequestBody OrderRequestDto orderRequestDto){

        return ResponseEntity.ok(
                orderService.createOrder(userId, orderRequestDto)
        );

    }


    @GetMapping
    @Operation(summary = "Get my orders", description = "Returns all orders belonging to the authenticated user.")
    public ResponseEntity<List<OrderRequestDto>> getMyOrders(
            @RequestHeader("X-User-Id") Long userId) {

        return ResponseEntity.ok(
                orderService.getOrdersByUserId(userId)
        );
    }
    @GetMapping("/{id}")
    @Operation(summary = "Get one order", description = "Returns one order belonging to the authenticated user.")
    public ResponseEntity<OrderRequestDto> getMyOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderService.getOrderById(userId, id)
        );
    }

    @PutMapping("/{orderId}/status")
    @Operation(summary = "Update order status", description = "Changes an order status, for example to CONFIRMED or CANCELLED.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Order status updated"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Invalid order state")
    })
    public ResponseEntity<Void> updateStatus(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        orderService.updateStatus(userId, orderId, status);
        return ResponseEntity.noContent().build();
    }



}
