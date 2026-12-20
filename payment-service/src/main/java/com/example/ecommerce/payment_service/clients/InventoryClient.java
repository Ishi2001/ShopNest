package com.example.ecommerce.payment_service.clients;

import com.example.ecommerce.payment_service.dto.InventoryRestoreRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", path = "/inventory")
public interface InventoryClient {
   // PUT /inventory/products/restore-stocks

    @PutMapping("/products/restore-stocks")
    void restoreStocks(
            @RequestBody InventoryRestoreRequest request
    );

}
