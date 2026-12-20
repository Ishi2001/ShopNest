package com.example.ecommerce.cart_service.integration;

import com.example.ecommerce.cart_service.clients.InventoryClient;
import com.example.ecommerce.cart_service.clients.OrderClient;
import com.example.ecommerce.cart_service.dto.OrderRequest;
import com.example.ecommerce.cart_service.dto.OrderResponse;
import com.example.ecommerce.cart_service.dto.ProductResponse;
import com.example.ecommerce.cart_service.entity.CartItem;
import com.example.ecommerce.cart_service.repository.CartItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class CartIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CartItemRepository cartItemRepository;
    @MockBean
    private InventoryClient inventoryClient;
    @MockBean
    private OrderClient orderClient;

    @BeforeEach
    void cleanDatabase() {
        cartItemRepository.deleteAll();
    }

    @Test
    void addItem_shouldSaveCartItem() throws Exception{
        Long userId = 7L;

        when(inventoryClient.getProduct(1L))
                .thenReturn(new ProductResponse(
                        1L,
                        "Smart TV",
                        799.99,
                        50
                ));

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
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.quantity").value(2));

        CartItem savedItem = cartItemRepository.findByUserId(userId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(userId, savedItem.getUserId());
        assertEquals(1L, savedItem.getProductId());
        assertEquals(2, savedItem.getQuantity());

        verify(inventoryClient).getProduct(1L);
    }

    @Test
    void addItem_shouldIncreaseQuantity_whenProductAlreadyExists() throws Exception{
        Long userId = 7L;
        Long productId = 1L;
        when(inventoryClient.getProduct(productId))
                .thenReturn(new ProductResponse(
                        productId,
                        "Smart TV",
                        799.99,
                        50
                ));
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
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.quantity").value(2));


        mockMvc.perform(post("/items")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": 1,
                                  "quantity": 3
                                }
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value(1))
            .andExpect(jsonPath("$.quantity").value(5));

        CartItem savedItem = cartItemRepository.findByUserId(userId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(userId, savedItem.getUserId());
        assertEquals(productId, savedItem.getProductId());
        assertEquals(5, savedItem.getQuantity());

        verify(inventoryClient, org.mockito.Mockito.times(2))
                .getProduct(productId);
    }

    @Test
    void getCart_shouldReturnUserCartItems() throws Exception{
        Long userId = 7L;
        Long otherUserId = 9L;
        Long productId = 1L;
        when(inventoryClient.getProduct(productId))
                .thenReturn(new ProductResponse(
                        productId,
                        "Smart TV",
                        799.99,
                        50
                ));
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
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.quantity").value(2));

        mockMvc.perform(get("/")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(
                        cartItemRepository.findByUserId(userId)
                                .stream()
                                .findFirst()
                                .orElseThrow()
                                .getId()))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].quantity").value(2));

        CartItem savedItem = cartItemRepository.findByUserId(userId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(userId, savedItem.getUserId());
        assertEquals(productId, savedItem.getProductId());
        assertEquals(2, savedItem.getQuantity());

        verify(inventoryClient).getProduct(productId);

        CartItem otherUserItem = new CartItem();
        otherUserItem.setUserId(otherUserId);
        otherUserItem.setProductId(8L);
        otherUserItem.setQuantity(4);
        cartItemRepository.save(otherUserItem);

        mockMvc.perform(get("/")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(productId))
                .andExpect(jsonPath("$[0].quantity").value(2))
                .andExpect(jsonPath("$[1]").doesNotExist());
    }

    @Test
    void updateItem_shouldChangeQuantity() throws Exception {
        Long userId = 7L;
        Long productId = 1L;
        CartItem savedItem = saveCartItem(userId, productId, 2);

        when(inventoryClient.getProduct(productId))
                .thenReturn(new ProductResponse(
                        productId,
                        "Smart TV",
                        799.99,
                        50
                ));

        mockMvc.perform(put("/items/" + productId)
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": 1,
                                  "quantity": 5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedItem.getId()))
                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.quantity").value(5));

        CartItem updatedItem = cartItemRepository.findById(savedItem.getId())
                .orElseThrow();

        assertEquals(5, updatedItem.getQuantity());
        verify(inventoryClient).getProduct(productId);
    }

    @Test
    void deleteItem_shouldRemoveCartItem() throws Exception {
        Long userId = 7L;
        Long productId = 1L;
        CartItem savedItem = saveCartItem(userId, productId, 2);

        mockMvc.perform(delete("/items/" + productId)
                        .header("X-User-Id", userId))
                .andExpect(status().isNoContent());

        assertTrue(cartItemRepository.findById(savedItem.getId()).isEmpty());
    }

    @Test
    void clearCart_shouldRemoveAllItemsForUser() throws Exception {
        Long userId = 7L;
        Long otherUserId = 9L;

        saveCartItem(userId, 1L, 2);
        saveCartItem(userId, 8L, 4);
        CartItem otherUserItem = saveCartItem(otherUserId, 3L, 1);

        mockMvc.perform(delete("/")
                        .header("X-User-Id", userId))
                .andExpect(status().isNoContent());

        assertTrue(cartItemRepository.findByUserId(userId).isEmpty());
        assertTrue(cartItemRepository.findById(otherUserItem.getId()).isPresent());
    }

    @Test
    void checkout_shouldReturnPendingOrderAndKeepCartItems() throws Exception {
        Long userId = 7L;
        Long addressId = 10L;
        saveCartItem(userId, 1L, 2);

        when(orderClient.createOrder(eq(userId), any(OrderRequest.class)))
                .thenReturn(new OrderResponse(
                        100L,
                        addressId,
                        200.0,
                        "PENDING"
                ));

        mockMvc.perform(post("/checkout")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.addressId").value(addressId))
                .andExpect(jsonPath("$.totalPrice").value(200.0))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));

        assertEquals(1, cartItemRepository.findByUserId(userId).size());
        verify(orderClient).createOrder(eq(userId), any(OrderRequest.class));
    }

    @Test
    void checkout_shouldReturnConflict_whenCartIsEmpty() throws Exception {
        Long userId = 7L;

        mockMvc.perform(post("/checkout")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": 10
                                }
                                """))
                .andExpect(status().isConflict());

        verify(orderClient, never()).createOrder(any(Long.class), any(OrderRequest.class));
    }

    @Test
    void addItem_shouldReturnBadRequest_whenQuantityIsInvalid() throws Exception {
        mockMvc.perform(post("/items")
                        .header("X-User-Id", 7L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": 1,
                                  "quantity": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        assertTrue(cartItemRepository.findAll().isEmpty());
        verify(inventoryClient, never()).getProduct(any(Long.class));
    }

    private CartItem saveCartItem(Long userId, Long productId, Integer quantity) {
        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        return cartItemRepository.save(item);
    }
}
