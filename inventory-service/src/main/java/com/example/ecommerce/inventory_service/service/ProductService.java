package com.example.ecommerce.inventory_service.service;

import com.example.ecommerce.inventory_service.dto.OrderRequestDto;
import com.example.ecommerce.inventory_service.dto.OrderRequestItemDto;
import com.example.ecommerce.inventory_service.dto.ProductDto;
import com.example.ecommerce.inventory_service.entity.Product;
import com.example.ecommerce.inventory_service.exception.InsufficientStockException;
import com.example.ecommerce.inventory_service.exception.InvalidQuantityException;
import com.example.ecommerce.inventory_service.exception.ProductNotFoundException;
import com.example.ecommerce.inventory_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public List<ProductDto> getAllInventory() {
        log.info("Fetching all inventory items");
        List<Product> inventories = productRepository.findAll();
        return inventories.stream()
                .map(product -> modelMapper.map(product, ProductDto.class))
                .toList();
    }

    public ProductDto getProductById(Long id) {
        log.info("Fetching Product with ID: {}", id);
        Optional<Product> inventory = productRepository.findById(id);
        return inventory.map(item -> modelMapper.map(item, ProductDto.class))
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));
    }

    @Transactional
    public Double reduceStocks(OrderRequestDto orderRequestDto) {
        log.info("Reducing the stocks");
        Double totalPrice=0.0;

        for(OrderRequestItemDto orderRequestItemDto: orderRequestDto.getItems()){
            Long productId= orderRequestItemDto.getProductId();
            Integer quantity=orderRequestItemDto.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new InvalidQuantityException(
                        "Quantity must be greater than zero"
                );
            }

            Product product=productRepository.findById(productId).orElseThrow(()->
                    new ProductNotFoundException("Product not found id :" + productId));

            if(product.getStock()<quantity){
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + productId
                );
            }
            product.setStock((product.getStock()-quantity));
            productRepository.save(product);
            totalPrice += quantity*product.getPrice();
        }
        return totalPrice;

    }

    @Transactional
    public void restoreStocks(OrderRequestDto orderRequestDto) {
        log.info("Restoring the stocks");

        for(OrderRequestItemDto orderRequestItemDto: orderRequestDto.getItems()){
            Long productId= orderRequestItemDto.getProductId();
            Integer quantity=orderRequestItemDto.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new InvalidQuantityException("Quantity must be greater than zero");
            }

            Product product=productRepository.findById(productId).orElseThrow(()->
                    new ProductNotFoundException("Product not found id :" + productId));


            product.setStock((product.getStock()+quantity));
            productRepository.save(product);

        }

    }
}
