package com.example.ecommerce.cart_service.controller;

import com.example.ecommerce.cart_service.dto.AddCartItemRequest;
import com.example.ecommerce.cart_service.dto.CartItemResponse;
import com.example.ecommerce.cart_service.dto.OrderResponse;
import com.example.ecommerce.cart_service.service.CartService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = CartController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "spring.config.import=optional:configserver:"
})
@AutoConfigureMockMvc(addFilters = false)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @Test
    void addItem_shouldReturnAddedItem() throws Exception {
        Long userId = 7L;
        AddCartItemRequest request = new AddCartItemRequest(1L, 2);
        CartItemResponse response = cartItem(7L, 2L, 3);

        when(cartService.addItem(userId, request)).thenReturn(response);

        mockMvc.perform(post("/items")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": 1,
                                  "quantity": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.productId").value(2))
                .andExpect(jsonPath("$.quantity").value(3));

        verify(cartService).addItem(userId, request);
    }

    @Test
    void getCart_shouldReturnCartItems() throws Exception {
        Long userId = 7L;
        when(cartService.getCart(userId))
                .thenReturn(List.of(cartItem(7L, 2L, 3)));

        mockMvc.perform(get("/")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].productId").value(2))
                .andExpect(jsonPath("$[0].quantity").value(3));

        verify(cartService).getCart(userId);
    }

    @Test
    void updateItem_shouldReturnUpdatedItem() throws Exception {
        Long userId = 7L;
        Long productId = 2L;
        CartItemResponse response = cartItem(7L, productId, 5);

        when(cartService.updateItem(userId, productId, 5))
                .thenReturn(response);

        mockMvc.perform(put("/items/" + productId)
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": 2,
                                  "quantity": 5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.productId").value(2))
                .andExpect(jsonPath("$.quantity").value(5));

        verify(cartService).updateItem(userId, productId, 5);
    }

    @Test
    void deleteItem_shouldReturnNoContent() throws Exception {
        Long userId = 7L;
        Long productId = 2L;
        doNothing().when(cartService).deleteItem(userId, productId);

        mockMvc.perform(delete("/items/" + productId)
                        .header("X-User-Id", userId))
                .andExpect(status().isNoContent());

        verify(cartService).deleteItem(userId, productId);
    }

    @Test
    void clearCart_shouldReturnNoContent() throws Exception {
        Long userId = 7L;
        doNothing().when(cartService).clearCart(userId);

        mockMvc.perform(delete("/")
                        .header("X-User-Id", userId))
                .andExpect(status().isNoContent());

        verify(cartService).clearCart(userId);
    }

    @Test
    void checkout_shouldReturnOrderResponse() throws Exception {
        Long userId = 7L;
        Long addressId = 10L;
        OrderResponse response = new OrderResponse(1L, addressId, 200.0, "PENDING");

        when(cartService.checkout(userId, addressId)).thenReturn(response);

        mockMvc.perform(post("/checkout")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.addressId").value(10))
                .andExpect(jsonPath("$.totalPrice").value(200.0))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));

        verify(cartService).checkout(userId, addressId);
    }

    private CartItemResponse cartItem(Long id, Long productId, Integer quantity) {
        return new CartItemResponse(id, productId, quantity);
    }
}
