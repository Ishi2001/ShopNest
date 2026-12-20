package com.example.ecommerce.inventory_service.controller;

import com.example.ecommerce.inventory_service.clients.OrdersFeignClient;
import com.example.ecommerce.inventory_service.dto.OrderRequestDto;
import com.example.ecommerce.inventory_service.dto.ProductDto;
import com.example.ecommerce.inventory_service.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Product catalog and stock management APIs")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;
    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    private final OrdersFeignClient ordersFeignClient;

    @GetMapping("/fetchOrders")
    @Operation(summary = "Fetch orders service response", description = "Calls the order service health/demo endpoint.")
    public String fetchFromOrdersService(HttpServletRequest httpServletRequest){
        log.info(httpServletRequest.getHeader("x-customer-header"));
//        ServiceInstance orderService=discoveryClient.getInstances("order-service").getFirst();

//       return restClient.get()
//                .uri(orderService.getUri()+"/orders/core/helloOrders")
//                .retrieve()
//                .body(String.class);
        return ordersFeignClient.helloOrders();
    }
    @GetMapping
    @Operation(summary = "Get all products", description = "Returns every product in the inventory.")
    @ApiResponse(responseCode = "200", description = "Products returned successfully")
    public ResponseEntity<List<ProductDto>> getAllInventory() {
        List<ProductDto> inventories = productService.getAllInventory();
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a product", description = "Returns one product by its product ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product returned successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductDto> getInventoryById(
            @Parameter(description = "Product ID", example = "7", required = true)
            @PathVariable Long id) {
        ProductDto inventory = productService.getProductById(id);
        return ResponseEntity.ok(inventory);
    }

    @PutMapping("/reduce-stocks")
    @Operation(summary = "Reduce product stock", description = "Reduces stock for the products in an order and returns the total price.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock reduced successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient stock")
    })
    public ResponseEntity<Double> reduceStocks(@RequestBody OrderRequestDto orderRequestDto){
       Double totalPrice= productService.reduceStocks(orderRequestDto);
       return ResponseEntity.ok(totalPrice);
    }
   @PutMapping("/restore-stocks")
   @Operation(summary = "Restore product stock", description = "Adds quantities back to inventory after a failed payment or cancelled order.")
   @ApiResponses({
           @ApiResponse(responseCode = "204", description = "Stock restored successfully"),
           @ApiResponse(responseCode = "404", description = "Product not found")
   })
   public ResponseEntity<Void> restoreStocks(@RequestBody OrderRequestDto orderRequestDto){

       productService.restoreStocks(orderRequestDto);
       return ResponseEntity.noContent().build();
   }

}
