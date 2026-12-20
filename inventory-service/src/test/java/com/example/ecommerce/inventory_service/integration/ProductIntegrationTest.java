package com.example.ecommerce.inventory_service.integration;

import com.example.ecommerce.inventory_service.entity.Product;
import com.example.ecommerce.inventory_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.config.import=optional:configserver:",
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:inventory-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    private Long productId;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        productId = productRepository
                .save(new Product(null, "Test Phone", 100.0, 10))
                .getId();
    }

    @Test
    void getProductById_shouldReturnProductFromDatabase() throws Exception {
        mockMvc.perform(get("/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value("Test Phone"))
                .andExpect(jsonPath("$.price").value(100.0))
                .andExpect(jsonPath("$.stock").value(10));


    }

    @Test
    void getProductById_shouldReturnNotFound_whenProductDoesNotExist() throws Exception {
        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void reduceStocks_shouldDecreaseProductStock() throws Exception {
        mockMvc.perform(put("/products/reduce-stocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "items": [
                                    {"productId": %d, "quantity": 2}
                                  ]
                                }
                                """.formatted(productId)))
                .andExpect(status().isOk())
                .andExpect(content().string("200.0"));

        Product product = productRepository.findById(productId).orElseThrow();
        assertEquals(8, product.getStock());
    }

    @Test
    void restoreStocks_shouldIncreaseProductStock() throws Exception {
        Product existingProduct = productRepository.findById(productId).orElseThrow();
        existingProduct.setStock(8);
        productRepository.save(existingProduct);

        mockMvc.perform(put("/products/restore-stocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "items": [
                                    {"productId": %d, "quantity": 2}
                                  ]
                                }
                                """.formatted(productId)))
                .andExpect(status().isNoContent());

        Product product = productRepository.findById(productId).orElseThrow();
        assertEquals(10, product.getStock());
    }
}
