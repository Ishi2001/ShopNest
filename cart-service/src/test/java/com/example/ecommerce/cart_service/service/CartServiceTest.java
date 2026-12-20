package com.example.ecommerce.cart_service.service;

import com.example.ecommerce.cart_service.clients.InventoryClient;
import com.example.ecommerce.cart_service.clients.OrderClient;
import com.example.ecommerce.cart_service.dto.AddCartItemRequest;
import com.example.ecommerce.cart_service.dto.CartItemResponse;
import com.example.ecommerce.cart_service.dto.OrderRequest;
import com.example.ecommerce.cart_service.dto.OrderResponse;
import com.example.ecommerce.cart_service.dto.ProductResponse;
import com.example.ecommerce.cart_service.entity.CartItem;
import com.example.ecommerce.cart_service.exception.CartEmptyException;
import com.example.ecommerce.cart_service.exception.CartItemNotFoundException;
import com.example.ecommerce.cart_service.exception.InvalidQuantityException;
import com.example.ecommerce.cart_service.repository.CartItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private InventoryClient inventoryClient;

    @Mock
    private OrderClient orderClient;

    @InjectMocks
    private CartService cartService;

    @Test
    void addItem_shouldAddNewItem_whenProductExists() {
        Long userId = 7L;
        AddCartItemRequest request = new AddCartItemRequest(3L, 2);

        when(inventoryClient.getProduct(3L))
                .thenReturn(new ProductResponse(3L, "Phone", 100.0, 10));
        when(cartItemRepository.findByUserIdAndProductId(userId, 3L))
                .thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItemResponse response = cartService.addItem(userId, request);

        assertEquals(3L, response.productId());
        assertEquals(2, response.quantity());
        verify(inventoryClient).getProduct(3L);
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addItem_shouldIncreaseQuantity_whenItemAlreadyExists() {
        Long userId = 7L;
        CartItem item = cartItem(9L, userId, 3L, 2);
        AddCartItemRequest request = new AddCartItemRequest(3L, 4);

        when(inventoryClient.getProduct(3L))
                .thenReturn(new ProductResponse(3L, "Phone", 100.0, 10));
        when(cartItemRepository.findByUserIdAndProductId(userId, 3L))
                .thenReturn(Optional.of(item));
        when(cartItemRepository.save(item)).thenReturn(item);

        CartItemResponse response = cartService.addItem(userId, request);

        assertEquals(6, response.quantity());
        verify(cartItemRepository).save(item);
    }

    @Test
    void addItem_shouldThrowException_whenQuantityIsInvalid() {
        AddCartItemRequest request = new AddCartItemRequest(3L, 0);

        assertThrows(
                InvalidQuantityException.class,
                () -> cartService.addItem(7L, request)
        );

        verifyNoInteractions(inventoryClient, cartItemRepository);
    }

    @Test
    void getCart_shouldReturnUserCart() {
        CartItem item = cartItem(9L, 7L, 3L, 2);
        when(cartItemRepository.findByUserId(7L))
                .thenReturn(List.of(item));

        List<CartItemResponse> response = cartService.getCart(7L);

        assertEquals(1, response.size());
        assertEquals(3L, response.get(0).productId());
        assertEquals(2, response.get(0).quantity());
        verify(cartItemRepository).findByUserId(7L);
    }

    @Test
    void updateItem_shouldUpdateQuantity_whenItemExists() {
        CartItem item = cartItem(9L, 7L, 3L, 2);

        when(inventoryClient.getProduct(3L))
                .thenReturn(new ProductResponse(3L, "Phone", 100.0, 10));
        when(cartItemRepository.findByUserIdAndProductId(7L, 3L))
                .thenReturn(Optional.of(item));
        when(cartItemRepository.save(item)).thenReturn(item);

        CartItemResponse response = cartService.updateItem(7L, 3L, 5);

        assertEquals(5, response.quantity());
        verify(cartItemRepository).save(item);
    }

    @Test
    void updateItem_shouldThrowException_whenQuantityIsInvalid() {
        assertThrows(
                InvalidQuantityException.class,
                () -> cartService.updateItem(7L, 3L, 0)
        );

        verifyNoInteractions(inventoryClient, cartItemRepository);
    }

    @Test
    void updateItem_shouldThrowException_whenItemDoesNotExist() {
        when(inventoryClient.getProduct(3L))
                .thenReturn(new ProductResponse(3L, "Phone", 100.0, 10));
        when(cartItemRepository.findByUserIdAndProductId(7L, 3L))
                .thenReturn(Optional.empty());

        assertThrows(
                CartItemNotFoundException.class,
                () -> cartService.updateItem(7L, 3L, 5)
        );

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void deleteItem_shouldDeleteItem_whenItemExists() {
        CartItem item = cartItem(9L, 7L, 3L, 2);
        when(cartItemRepository.findByUserIdAndProductId(7L, 3L))
                .thenReturn(Optional.of(item));

        cartService.deleteItem(7L, 3L);

        verify(cartItemRepository).delete(item);
    }

    @Test
    void deleteItem_shouldThrowException_whenItemDoesNotExist() {
        when(cartItemRepository.findByUserIdAndProductId(7L, 3L))
                .thenReturn(Optional.empty());

        assertThrows(
                CartItemNotFoundException.class,
                () -> cartService.deleteItem(7L, 3L)
        );

        verify(cartItemRepository, never()).delete(any(CartItem.class));
    }

    @Test
    void clearCart_shouldDeleteAllItemsForUser() {
        cartService.clearCart(7L);

        verify(cartItemRepository).deleteByUserId(7L);
    }

    @Test
    void checkout_shouldCreateOrder_whenCartHasItems() {
        CartItem item = cartItem(9L, 7L, 3L, 2);
        OrderResponse expected = new OrderResponse(20L, 10L, 200.0, "PENDING");

        when(cartItemRepository.findByUserId(7L))
                .thenReturn(List.of(item));
        when(orderClient.createOrder(eq(7L), any(OrderRequest.class)))
                .thenReturn(expected);

        OrderResponse response = cartService.checkout(7L, 10L);

        assertEquals(expected, response);

        ArgumentCaptor<OrderRequest> captor =
                ArgumentCaptor.forClass(OrderRequest.class);
        verify(orderClient).createOrder(eq(7L), captor.capture());
        assertEquals(10L, captor.getValue().addressId());
        assertEquals(1, captor.getValue().items().size());
        assertEquals(3L, captor.getValue().items().get(0).productId());
        assertEquals(2, captor.getValue().items().get(0).quantity());
    }

    @Test
    void checkout_shouldThrowException_whenCartIsEmpty() {
        when(cartItemRepository.findByUserId(7L))
                .thenReturn(List.of());

        assertThrows(
                CartEmptyException.class,
                () -> cartService.checkout(7L, 10L)
        );

        verifyNoInteractions(orderClient);
    }

    private CartItem cartItem(
            Long id,
            Long userId,
            Long productId,
            Integer quantity) {

        CartItem item = new CartItem();
        item.setId(id);
        item.setUserId(userId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        return item;
    }
}
