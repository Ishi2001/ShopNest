package com.example.ecommerce.payment_service.integration;

import com.example.ecommerce.payment_service.clients.CartClient;
import com.example.ecommerce.payment_service.clients.InventoryClient;
import com.example.ecommerce.payment_service.clients.OrderClient;
import com.example.ecommerce.payment_service.dto.InventoryRestoreItem;
import com.example.ecommerce.payment_service.dto.InventoryRestoreRequest;
import com.example.ecommerce.payment_service.dto.OrderItemResponse;
import com.example.ecommerce.payment_service.dto.OrderResponse;
import com.example.ecommerce.payment_service.entity.Payment;
import com.example.ecommerce.payment_service.entity.PaymentStatus;
import com.example.ecommerce.payment_service.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class PaymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentRepository paymentRepository;

    @MockBean
    private OrderClient orderClient;

    @MockBean
    private InventoryClient inventoryClient;

    @MockBean
    private CartClient cartClient;

    @BeforeEach
    void cleanDatabase() {
        paymentRepository.deleteAll();
    }

    @Test
    void createPayment_shouldCreatePendingPayment() throws Exception {
        Long userId = 7L;
        Long orderId = 20L;

        when(orderClient.getOrder(userId, orderId))
                .thenReturn(new OrderResponse(
                        orderId,
                        userId,
                        10L,
                        BigDecimal.valueOf(200.0),
                        "PENDING",
                        List.of()
                ));

        mockMvc.perform(post("/core/orders/" + orderId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.amount").value(200.0))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.providerPaymentId")
                        .value(startsWith("FAKE-PAYMENT-")))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        Payment savedPayment = paymentRepository.findByOrderId(orderId)
                .orElseThrow();

        assertEquals(orderId, savedPayment.getOrderId());
        assertEquals(userId, savedPayment.getUserId());
        assertEquals(
                0,
                savedPayment.getAmount().compareTo(BigDecimal.valueOf(200.0))
        );
        assertEquals(PaymentStatus.PENDING, savedPayment.getStatus());
        assertTrue(savedPayment.getProviderPaymentId().startsWith("FAKE-PAYMENT-"));
        assertNotNull(savedPayment.getCreatedAt());

        verify(orderClient).getOrder(eq(userId), eq(orderId));
    }

    @Test
    void getPayment_shouldReturnPaymentForUser() throws Exception {
        Long userId = 7L;
        Long orderId = 20L;

        when(orderClient.getOrder(userId, orderId))
                .thenReturn(new OrderResponse(
                        orderId,
                        userId,
                        10L,
                        BigDecimal.valueOf(200.0),
                        "PENDING",
                        List.of()
                ));

        mockMvc.perform(post("/core/orders/" + orderId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk());

        Payment savedPayment = paymentRepository.findByOrderId(orderId)
                .orElseThrow();
        Long paymentId = savedPayment.getId();

        mockMvc.perform(get("/core/" + paymentId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(paymentId))
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.amount").value(200.0))
                .andExpect(jsonPath("$.status").value("PENDING"));

        assertEquals(orderId, savedPayment.getOrderId());
        assertEquals(userId, savedPayment.getUserId());
        assertEquals(
                0,
                savedPayment.getAmount().compareTo(BigDecimal.valueOf(200.0))
        );
        assertEquals(PaymentStatus.PENDING, savedPayment.getStatus());
        assertTrue(savedPayment.getProviderPaymentId().startsWith("FAKE-PAYMENT-"));
        assertNotNull(savedPayment.getCreatedAt());

        verify(orderClient).getOrder(eq(userId), eq(orderId));
    }

    @Test
    void completePayment_shouldMarkPaymentAsPaid_andClearCart() throws Exception {
        Long userId = 7L;
        Long orderId = 20L;

        when(orderClient.getOrder(userId, orderId))
                .thenReturn(new OrderResponse(
                        orderId,
                        userId,
                        10L,
                        BigDecimal.valueOf(200.0),
                        "PENDING",
                        List.of()
                ));

        mockMvc.perform(post("/core/orders/" + orderId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk());

        Payment savedPayment = paymentRepository.findByOrderId(orderId)
                .orElseThrow();
        Long paymentId = savedPayment.getId();

        mockMvc.perform(put("/core/" + paymentId + "/complete")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(paymentId))
                .andExpect(jsonPath("$.status").value("PAID"));

        Payment updatedPayment = paymentRepository.findById(paymentId)
                .orElseThrow();

        assertEquals(orderId, updatedPayment.getOrderId());
        assertEquals(userId, updatedPayment.getUserId());
        assertEquals(
                0,
                updatedPayment.getAmount().compareTo(BigDecimal.valueOf(200.0))
        );
        assertEquals(PaymentStatus.PAID, updatedPayment.getStatus());
        assertTrue(updatedPayment.getProviderPaymentId().startsWith("FAKE-PAYMENT-"));
        assertNotNull(updatedPayment.getCreatedAt());

        verify(orderClient).getOrder(eq(userId), eq(orderId));
        verify(orderClient).updateOrderStatus(userId, orderId, "CONFIRMED");
        verify(cartClient).clearCart(userId);
    }

    @Test
    void failedPayment_shouldMarkPaymentAsFailed_restoreInventory_andKeepCart() throws Exception {
        Long userId = 7L;
        Long orderId = 20L;

        OrderResponse orderResponse = new OrderResponse(
                orderId,
                userId,
                10L,
                BigDecimal.valueOf(200.0),
                "PENDING",
                List.of(new OrderItemResponse(
                        1L,
                        3L,
                        2
                ))
        );

        when(orderClient.getOrder(userId, orderId))
                .thenReturn(orderResponse);

        mockMvc.perform(post("/core/orders/" + orderId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk());

        Payment savedPayment = paymentRepository.findByOrderId(orderId)
                .orElseThrow();
        Long paymentId = savedPayment.getId();

        mockMvc.perform(put("/core/" + paymentId + "/fail")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(paymentId))
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.status").value("FAILED"));

        Payment updatedPayment = paymentRepository.findById(paymentId)
                .orElseThrow();

        assertEquals(PaymentStatus.FAILED, updatedPayment.getStatus());
        assertEquals(orderId, updatedPayment.getOrderId());
        assertEquals(userId, updatedPayment.getUserId());

        verify(orderClient, org.mockito.Mockito.times(2))
                .getOrder(userId, orderId);
        verify(inventoryClient).restoreStocks(
                new InventoryRestoreRequest(List.of(
                        new InventoryRestoreItem(3L, 2)
                ))
        );
        verify(orderClient).updateOrderStatus(userId, orderId, "CANCELLED");
        verify(cartClient, never()).clearCart(userId);
    }
}
