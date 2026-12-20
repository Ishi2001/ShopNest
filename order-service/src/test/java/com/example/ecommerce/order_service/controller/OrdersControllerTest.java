package com.example.ecommerce.order_service.controller;

import com.example.ecommerce.order_service.config.FeaturesEnableConfig;
import com.example.ecommerce.order_service.dto.OrderRequestDto;
import com.example.ecommerce.order_service.dto.OrderRequestItemDto;
import com.example.ecommerce.order_service.entity.OrderStatus;
import com.example.ecommerce.order_service.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = OrdersController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "spring.config.import=optional:configserver:",
        "my.variable=test-value"
})
@AutoConfigureMockMvc(addFilters = false)
public class OrdersControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private FeaturesEnableConfig featuresEnableConfig;

    private static final String BASE_URL = "/core";

    private OrderRequestDto createOrderResponse() {
        OrderRequestDto order = new OrderRequestDto();
        order.setId(1L);
        order.setUserId(7L);
        order.setAddressId(10L);
        order.setTotalPrice(BigDecimal.valueOf(200.00));
        order.setOrderStatus(OrderStatus.PENDING);

        OrderRequestItemDto item = new OrderRequestItemDto();
        item.setProductId(1L);
        item.setQuantity(2);
        order.setItems(List.of(item));
        return order;
    }

    private String orderJson() {
        return """
                {
                  "addressId": 10,
                  "items": [
                    {
                      "productId": 1,
                      "quantity": 2
                    }
                  ]
                }
                """;
    }

    private String invalidOrderJson() {
        return """
                {
                  "addressId": null,
                  "items": []
                }
                """;
    }

    @Test
    void helloOrders_shouldReturnTrackingMessage() throws Exception{
        when(featuresEnableConfig.isUserTrackingEnabled()).thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/helloOrders"))
                .andExpect(status().isOk())
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                .content().string("User tracking enabled wohoo, my variable is: test-value")
                );
    }

    @Test
    void createOrder_shouldReturnCreatedOrder() throws Exception{
        Long userId = 7L;
        OrderRequestDto order = createOrderResponse();

        when(orderService.createOrder(eq(userId), any(OrderRequestDto.class)))
                .thenReturn(order);

        mockMvc.perform(post(BASE_URL + "/create-order")
                        .header("X-User-Id", userId)
                        .contentType(APPLICATION_JSON)
                        .content(orderJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.addressId").value(10))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));

        verify(orderService).createOrder(eq(userId), any(OrderRequestDto.class));
    }


    @Test
    void createOrder_shouldReturnBadRequest_whenUserIdHeaderIsMissing() throws Exception{
        mockMvc.perform(post(BASE_URL + "/create-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson()))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(any(), any());
    }
    @Test
    void createOrder_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception{
        Long userId = 7L;
        mockMvc.perform(post(BASE_URL + "/create-order")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidOrderJson()))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(any(), any());
    }
    @Test
    void getMyOrders_shouldReturnUserOrders()throws Exception{
        Long userId = 7L;
        OrderRequestDto order1 = createOrderResponse();

        List<OrderRequestDto> orders = List.of(order1);

        when(orderService.getOrdersByUserId(eq(userId)))
                .thenReturn(orders);

        mockMvc.perform(get(BASE_URL)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].addressId").value(10))
                .andExpect(jsonPath("$[0].userId").value(7))
                .andExpect(jsonPath("$[0].orderStatus").value("PENDING"));

        verify(orderService).getOrdersByUserId(eq(userId));
    }
    @Test
    void getMyOrders_shouldReturnBadRequest_whenUserIdHeaderIsMissing() throws Exception{
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).getOrdersByUserId(any());
    }
    @Test
    void getMyOrder_shouldReturnOrder() throws Exception{
        Long userId = 7L;
        Long orderId = 1L;
        when(orderService.getOrderById(userId, orderId))
                .thenReturn(createOrderResponse());

        mockMvc.perform(get(BASE_URL + "/" + orderId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.addressId").value(10))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));

        verify(orderService).getOrderById(userId, orderId);
    }

    @Test
    void updateStatus_shouldReturnNoContent() throws Exception{
        Long userId = 7L;
        Long orderId=1L;

        doNothing().when(orderService)
                .updateStatus(userId, orderId, OrderStatus.CONFIRMED);

        mockMvc.perform(put(BASE_URL + "/" + orderId + "/status")
                        .header("X-User-Id", userId)
                        .param("status", "CONFIRMED"))
                .andExpect(status().isNoContent());

        verify(orderService).updateStatus(userId, orderId, OrderStatus.CONFIRMED);
    }
}
