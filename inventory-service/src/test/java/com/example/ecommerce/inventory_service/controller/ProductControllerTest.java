package com.example.ecommerce.inventory_service.controller;

import com.example.ecommerce.inventory_service.clients.OrdersFeignClient;
import com.example.ecommerce.inventory_service.dto.OrderRequestDto;
import com.example.ecommerce.inventory_service.dto.ProductDto;
import com.example.ecommerce.inventory_service.exception.ProductNotFoundException;
import com.example.ecommerce.inventory_service.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        value = ProductController.class,
        properties = {
                "spring.cloud.config.enabled=false",
                "spring.cloud.config.import-check.enabled=false",
                "spring.config.import=optional:configserver:"
        }
)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private DiscoveryClient discoveryClient;

    @MockBean
    private RestClient restClient;

    @MockBean
    private OrdersFeignClient ordersFeignClient;

    @Test
    void getAllInventory_shouldReturnOk() throws Exception {
        ProductDto product = product(1L, "Phone", 100.0, 10);

        when(productService.getAllInventory()).thenReturn(List.of(product));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Phone"))
                .andExpect(jsonPath("$[0].price").value(100.0))
                .andExpect(jsonPath("$[0].stock").value(10));

        verify(productService).getAllInventory();
    }

    @Test
    void getInventoryById_shouldReturnProduct() throws Exception {
        ProductDto product = product(1L, "Phone", 100.0, 10);

        when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Phone"))
                .andExpect(jsonPath("$.stock").value(10));

        verify(productService).getProductById(1L);
    }

    @Test
    void getInventoryById_shouldReturnNotFound() throws Exception {
        when(productService.getProductById(999L))
                .thenThrow(new ProductNotFoundException("Product not found"));

        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound());

        verify(productService).getProductById(999L);
    }

    @Test
    void reduceStocks_shouldReturnTotalPrice() throws Exception {
        when(productService.reduceStocks(any(OrderRequestDto.class)))
                .thenReturn(200.0);

        mockMvc.perform(put("/products/reduce-stocks")
                        .contentType("application/json")
                        .content("""
                                {
                                  "items": [
                                    {"productId": 1, "quantity": 2}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("200.0"));

        verify(productService).reduceStocks(any(OrderRequestDto.class));
    }

    @Test
    void restoreStocks_shouldReturnNoContent() throws Exception {
        doNothing().when(productService)
                .restoreStocks(any(OrderRequestDto.class));

        mockMvc.perform(put("/products/restore-stocks")
                        .contentType("application/json")
                        .content("""
                                {
                                  "items": [
                                    {"productId": 1, "quantity": 2}
                                  ]
                                }
                                """))
                .andExpect(status().isNoContent());

        verify(productService).restoreStocks(any(OrderRequestDto.class));
    }

    private ProductDto product(
            Long id,
            String name,
            Double price,
            Integer stock) {

        ProductDto product = new ProductDto();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        return product;
    }
}
