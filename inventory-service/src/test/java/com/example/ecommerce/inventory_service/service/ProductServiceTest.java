package com.example.ecommerce.inventory_service.service;

import com.example.ecommerce.inventory_service.dto.OrderRequestDto;
import com.example.ecommerce.inventory_service.dto.OrderRequestItemDto;
import com.example.ecommerce.inventory_service.dto.ProductDto;
import com.example.ecommerce.inventory_service.entity.Product;
import com.example.ecommerce.inventory_service.exception.InsufficientStockException;
import com.example.ecommerce.inventory_service.exception.InvalidQuantityException;
import com.example.ecommerce.inventory_service.exception.ProductNotFoundException;
import com.example.ecommerce.inventory_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ProductService productService;

    private Product mockProduct;
    private ProductDto mockProductDto;

    @BeforeEach
    void setUp() {
        mockProduct = Product.builder()
                .id(1L)
                .name("Phone")
                .price(100.0)
                .stock(10)
                .build();

        mockProductDto = modelMapper.map(mockProduct,ProductDto.class);
    }

    @Test
    void reduceStocks_shouldReduceStockAndReturnTotalPrice() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(mockProduct));

        OrderRequestDto request = request(1L, 2);

        Double total = productService.reduceStocks(request);

        assertEquals(8, mockProduct.getStock());
        assertEquals(200.0, total);
        verify(productRepository).save(mockProduct);
    }

    @Test
    void reduceStocks_shouldThrowException_whenStockIsInsufficient() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(mockProduct));

        OrderRequestDto request = request(1L, 11);

        assertThrows(
                InsufficientStockException.class,
                () -> productService.reduceStocks(request)
        );

        verify(productRepository, never()).save(mockProduct);
    }

    @Test
    void reduceStocks_shouldThrowException_whenQuantityIsInvalid() {
        OrderRequestDto request = request(1L, 0);

        assertThrows(
                InvalidQuantityException.class,
                () -> productService.reduceStocks(request)
        );

        verify(productRepository, never()).findById(anyLong());
    }

    @Test
    void reduceStocks_shouldThrowException_whenProductDoesNotExist() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        OrderRequestDto request = request(99L, 2);

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.reduceStocks(request)
        );
    }

    @Test
    void restoreStocks_shouldIncreaseStock() {
        Product product = Product.builder()
                .id(1L)
                .name("Phone")
                .price(100.0)
                .stock(8)
                .build();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        OrderRequestDto request = request(1L, 2);

        productService.restoreStocks(request);

        assertEquals(10, product.getStock());
        verify(productRepository).save(product);
    }

    @Test
    void restoreStocks_shouldThrowException_whenQuantityIsInvalid() {
        OrderRequestDto request = request(1L, -1);

        assertThrows(
                InvalidQuantityException.class,
                () -> productService.restoreStocks(request)
        );

        verify(productRepository, never()).findById(anyLong());
    }
    @Test
    void getAllInventory_shouldReturnAllProducts() {
        Product product1 = Product.builder()
                .id(1L)
                .name("Phone")
                .price(100.0)
                .stock(10)
                .build();

        Product product2 = Product.builder()
                .id(2L)
                .name("Laptop")
                .price(500.0)
                .stock(5)
                .build();

        ProductDto productDto1 = new ProductDto();
        productDto1.setId(1L);
        productDto1.setName("Phone");
        productDto1.setPrice(100.0);
        productDto1.setStock(10);

        ProductDto productDto2 = new ProductDto();
        productDto2.setId(2L);
        productDto2.setName("Laptop");
        productDto2.setPrice(500.0);
        productDto2.setStock(5);

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2));

        when(modelMapper.map(product1, ProductDto.class))
                .thenReturn(productDto1);

        when(modelMapper.map(product2, ProductDto.class))
                .thenReturn(productDto2);

        List<ProductDto> actualProducts =
                productService.getAllInventory();

        assertEquals(2, actualProducts.size());
        assertEquals(productDto1, actualProducts.get(0));
        assertEquals(productDto2, actualProducts.get(1));

        verify(productRepository, times(1)).findAll();
        verify(modelMapper).map(product1, ProductDto.class);
        verify(modelMapper).map(product2, ProductDto.class);
    }
    @Test
    void getProductById_shouldThrowException_whenProductDoesNotExist(){
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(99L)
        );

        verify(productRepository).findById(99L);

    }

    private OrderRequestDto request(
            Long productId,
            Integer quantity) {

        OrderRequestItemDto item = new OrderRequestItemDto();
        item.setProductId(productId);
        item.setQuantity(quantity);

        OrderRequestDto request = new OrderRequestDto();
        request.setItems(List.of(item));

        return request;
    }
}
