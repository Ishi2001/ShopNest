package com.example.ecommerce.order_service.integration;

import com.example.ecommerce.order_service.clients.InventoryOpenFeignClient;
import com.example.ecommerce.order_service.clients.UserOpenFeignClient;
import com.example.ecommerce.order_service.dto.AddressResponse;
import com.example.ecommerce.order_service.dto.OrderRequestDto;
import com.example.ecommerce.order_service.entity.OrderStatus;
import com.example.ecommerce.order_service.entity.Orders;
import com.example.ecommerce.order_service.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class OrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrdersRepository ordersRepository;

    @MockBean
    private UserOpenFeignClient userOpenFeignClient;

    @MockBean
    private InventoryOpenFeignClient inventoryOpenFeignClient;

    @BeforeEach
    void cleanDatabase() {
        ordersRepository.deleteAll();
        when(userOpenFeignClient.getAddress(anyLong(), anyLong()))
                .thenReturn(addressResponse());
        when(inventoryOpenFeignClient.reduceStocks(any(OrderRequestDto.class)))
                .thenReturn(200.0);
    }

    @Test
    void createOrder_shouldPersistPendingOrder() throws Exception {
        mockMvc.perform(post("/core/create-order")
                        .header("X-User-Id", 7L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.addressId").value(10))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"))
                .andExpect(jsonPath("$.totalPrice").value(200.0));

        Orders savedOrder = ordersRepository.findAll().stream()
                .findFirst()
                .orElseThrow();

        assertEquals(7L, savedOrder.getUserId());
        assertEquals(10L, savedOrder.getAddressId());
        assertEquals(OrderStatus.PENDING, savedOrder.getOrderStatus());
        assertEquals(200.0, savedOrder.getTotalPrice());
        assertEquals(1, savedOrder.getItems().size());
    }

    @Test
    void getMyOrders_shouldReturnOrdersForUser() throws Exception {
        Orders order = createOrder(7L, 10L, OrderStatus.PENDING);

        mockMvc.perform(get("/core")
                        .header("X-User-Id", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(order.getId()))
                .andExpect(jsonPath("$[0].userId").value(7))
                .andExpect(jsonPath("$[0].orderStatus").value("PENDING"));
    }

    @Test
    void getMyOrder_shouldReturnOrderBelongingToUser() throws Exception {
        Orders order = createOrder(7L, 10L, OrderStatus.PENDING);

        mockMvc.perform(get("/core/" + order.getId())
                        .header("X-User-Id", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()))
                .andExpect(jsonPath("$.addressId").value(10))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));
    }

    @Test
    void updateStatus_shouldConfirmPendingOrder() throws Exception {
        Orders order = createOrder(7L, 10L, OrderStatus.PENDING);

        mockMvc.perform(put("/core/" + order.getId() + "/status")
                        .header("X-User-Id", 7L)
                        .queryParam("status", "CONFIRMED"))
                .andExpect(status().isNoContent());

        Orders updatedOrder = ordersRepository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.CONFIRMED, updatedOrder.getOrderStatus());
    }

    @Test
    void updateStatus_shouldCancelPendingOrder() throws Exception {
        Orders order = createOrder(7L, 10L, OrderStatus.PENDING);

        mockMvc.perform(put("/core/" + order.getId() + "/status")
                        .header("X-User-Id", 7L)
                        .queryParam("status", "CANCELLED"))
                .andExpect(status().isNoContent());

        Orders updatedOrder = ordersRepository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.CANCELLED, updatedOrder.getOrderStatus());
    }

    @Test
    void getMyOrder_shouldReturnNotFound_forAnotherUser() throws Exception {
        Orders order = createOrder(7L, 10L, OrderStatus.PENDING);

        mockMvc.perform(get("/core/" + order.getId())
                        .header("X-User-Id", 99L))
                .andExpect(status().isNotFound());
    }

    private Orders createOrder(Long userId, Long addressId, OrderStatus status) throws Exception {
        mockMvc.perform(post("/core/create-order")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson()))
                .andExpect(status().isOk());

        Orders order = ordersRepository.findAll().stream()
                .findFirst()
                .orElseThrow();

        order.setOrderStatus(status);
        return ordersRepository.save(order);
    }

    private AddressResponse addressResponse() {
        return new AddressResponse(
                10L,
                "John Doe",
                "9876543210",
                "Main Street",
                "Apartment 2A",
                "Delhi",
                "Delhi",
                "110001",
                "India",
                true
        );
    }

    private String orderJson() {
        return """
                {
                  "addressId": 10,
                  "items": [
                    {
                      "productId": 3,
                      "quantity": 2
                    }
                  ]
                }
                """;
    }
}
