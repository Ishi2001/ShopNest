package com.example.ecommerce.cart_service.service;

import com.example.ecommerce.cart_service.clients.InventoryClient;
import com.example.ecommerce.cart_service.clients.OrderClient;
import com.example.ecommerce.cart_service.dto.*;
import com.example.ecommerce.cart_service.entity.CartItem;
import com.example.ecommerce.cart_service.exception.CartEmptyException;
import com.example.ecommerce.cart_service.exception.CartItemNotFoundException;
import com.example.ecommerce.cart_service.exception.InvalidQuantityException;
import com.example.ecommerce.cart_service.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final InventoryClient inventoryClient;
    private final OrderClient orderClient;

    public CartItemResponse addItem(
            Long userId,
            AddCartItemRequest request) {

        if (request.quantity() == null ||
                request.quantity() <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than zero"
            );
        }

        inventoryClient.getProduct(request.productId());

        CartItem item = cartItemRepository
                .findByUserIdAndProductId(
                        userId,
                        request.productId()
                )
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();

                    newItem.setUserId(userId);
                    newItem.setProductId(request.productId());
                    newItem.setQuantity(0);
                    return newItem;
                });

        item.setQuantity(item.getQuantity() + request.quantity());

        return toResponse(
                cartItemRepository.save(item)
        );
    }

    public List<CartItemResponse> getCart(Long userId) {
        return cartItemRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CartItemResponse toResponse(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getProductId(),
                item.getQuantity()
        );
    }

    public CartItemResponse updateItem(
            Long userId,
            Long productId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than zero"
            );
        }

        // Confirm that the product exists
        inventoryClient.getProduct(productId);

        CartItem item = cartItemRepository
                .findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Product is not in the cart"
                ));

        item.setQuantity(quantity);

        return toResponse(
                cartItemRepository.save(item)
        );
    }

    public void deleteItem(Long userId, Long productId) {

        CartItem item = cartItemRepository
                .findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Product is not in the cart"
                ));

        cartItemRepository.delete(item);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
    public OrderResponse checkout(
            Long userId,
            Long addressId) {

        List<CartItem> cartItems =
                cartItemRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            throw new CartEmptyException("Cart is empty");
        }

        List<OrderItemRequest> items = cartItems.stream()
                .map(item -> new OrderItemRequest(
                        item.getProductId(),
                        item.getQuantity()
                ))
                .toList();

        OrderRequest orderRequest =
                new OrderRequest(addressId, items);

        OrderResponse orderResponse =
                orderClient.createOrder(userId, orderRequest);

        return orderResponse;
    }
}
