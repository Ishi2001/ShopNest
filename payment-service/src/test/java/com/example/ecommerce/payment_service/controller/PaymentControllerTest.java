package com.example.ecommerce.payment_service.controller;

import com.example.ecommerce.payment_service.dto.PaymentResponse;
import com.example.ecommerce.payment_service.entity.PaymentStatus;
import com.example.ecommerce.payment_service.exception.PaymentNotFoundException;
import com.example.ecommerce.payment_service.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = PaymentController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "spring.config.import=optional:configserver:"
})
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Test
    void createPayment_shouldReturnPayment() throws Exception {
        Long userId = 7L;
        Long orderId = 20L;
        PaymentResponse response = payment(1L, orderId, userId, PaymentStatus.PENDING);
        when(paymentService.createPayment(userId, orderId)).thenReturn(response);

        mockMvc.perform(post("/core/orders/" + orderId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderId").value(20))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.amount").value(200.0))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.providerPaymentId").value("fake-payment-1"));

        verify(paymentService).createPayment(userId, orderId);
    }

    @Test
    void getPayment_shouldReturnPayment() throws Exception {
        Long userId = 7L;
        Long paymentId = 1L;
        PaymentResponse response = payment(paymentId, 20L, userId, PaymentStatus.PENDING);
        when(paymentService.getPayment(userId, paymentId)).thenReturn(response);

        mockMvc.perform(get("/core/" + paymentId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderId").value(20))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(paymentService).getPayment(userId, paymentId);
    }

    @Test
    void completePayment_shouldReturnPaidPayment() throws Exception {
        Long userId = 7L;
        Long paymentId = 1L;
        PaymentResponse response = payment(paymentId, 20L, userId, PaymentStatus.PAID);
        when(paymentService.completePayment(userId, paymentId)).thenReturn(response);

        mockMvc.perform(put("/core/" + paymentId + "/complete")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PAID"));

        verify(paymentService).completePayment(userId, paymentId);
    }

    @Test
    void failedPayment_shouldReturnFailedPayment() throws Exception {
        Long userId = 7L;
        Long paymentId = 1L;
        PaymentResponse response = payment(paymentId, 20L, userId, PaymentStatus.FAILED);
        when(paymentService.failedPayment(userId, paymentId)).thenReturn(response);

        mockMvc.perform(put("/core/" + paymentId + "/fail")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("FAILED"));

        verify(paymentService).failedPayment(userId, paymentId);
    }

    @Test
    void createPayment_shouldReturnBadRequest_whenUserIdHeaderIsMissing() throws Exception {
        mockMvc.perform(post("/core/orders/20"))
                .andExpect(status().isBadRequest());

        verify(paymentService, never()).createPayment(7L, 20L);
    }

    @Test
    void getPayment_shouldReturnNotFound_whenPaymentDoesNotExist() throws Exception {
        Long userId = 7L;
        Long paymentId = 99L;
        when(paymentService.getPayment(userId, paymentId))
                .thenThrow(new PaymentNotFoundException("Payment not found"));

        mockMvc.perform(get("/core/" + paymentId)
                        .header("X-User-Id", userId))
                .andExpect(status().isNotFound());

        verify(paymentService).getPayment(userId, paymentId);
    }

    private PaymentResponse payment(
            Long id,
            Long orderId,
            Long userId,
            PaymentStatus status) {
        return new PaymentResponse(
                id,
                orderId,
                userId,
                BigDecimal.valueOf(200.0),
                status,
                "fake-payment-" + id,
                Instant.parse("2026-01-01T00:00:00Z")
        );
    }
}
