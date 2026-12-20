package com.example.ecommerce.payment_service.service;

import com.example.ecommerce.payment_service.clients.CartClient;
import com.example.ecommerce.payment_service.clients.InventoryClient;
import com.example.ecommerce.payment_service.clients.OrderClient;
import com.example.ecommerce.payment_service.dto.InventoryRestoreRequest;
import com.example.ecommerce.payment_service.dto.OrderItemResponse;
import com.example.ecommerce.payment_service.dto.OrderResponse;
import com.example.ecommerce.payment_service.dto.PaymentResponse;
import com.example.ecommerce.payment_service.entity.Payment;
import com.example.ecommerce.payment_service.entity.PaymentStatus;
import com.example.ecommerce.payment_service.exception.DuplicatePaymentException;
import com.example.ecommerce.payment_service.exception.InvalidPaymentStateException;
import com.example.ecommerce.payment_service.exception.OrderNotFoundException;
import com.example.ecommerce.payment_service.exception.PaymentNotFoundException;
import com.example.ecommerce.payment_service.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderClient orderClient;

    @Mock
    private CartClient cartClient;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createPayment_shouldCreatePendingPayment_whenOrderIsPending() {
        Long userId = 7L;
        Long orderId = 20L;
        OrderResponse order = pendingOrder(orderId);

        when(orderClient.getOrder(userId, orderId)).thenReturn(order);
        when(paymentRepository.existsByOrderId(orderId)).thenReturn(false);
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment payment = invocation.getArgument(0);
                    payment.setId(1L);
                    return payment;
                });

        PaymentResponse response =
                paymentService.createPayment(userId, orderId);

        assertEquals(1L, response.id());
        assertEquals(orderId, response.orderId());
        assertEquals(userId, response.userId());
        assertEquals(BigDecimal.valueOf(200.0), response.amount());
        assertEquals(PaymentStatus.PENDING, response.status());
        assertTrue(response.providerPaymentId().startsWith("FAKE-PAYMENT-"));
        assertNotNull(response.createdAt());

        verify(orderClient).getOrder(userId, orderId);
        verify(paymentRepository).existsByOrderId(orderId);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void createPayment_shouldThrowException_whenOrderDoesNotExist() {
        when(orderClient.getOrder(7L, 20L)).thenReturn(null);

        assertThrows(
                OrderNotFoundException.class,
                () -> paymentService.createPayment(7L, 20L)
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPayment_shouldThrowException_whenOrderIsNotPending() {
        OrderResponse order = new OrderResponse(
                20L,
                7L,
                10L,
                BigDecimal.valueOf(200.0),
                "CONFIRMED",
                List.of()
        );

        when(orderClient.getOrder(7L, 20L)).thenReturn(order);

        assertThrows(
                InvalidPaymentStateException.class,
                () -> paymentService.createPayment(7L, 20L)
        );

        verify(paymentRepository, never()).existsByOrderId(anyLong());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void createPayment_shouldThrowException_whenPaymentAlreadyExists() {
        when(orderClient.getOrder(7L, 20L)).thenReturn(pendingOrder(20L));
        when(paymentRepository.existsByOrderId(20L)).thenReturn(true);

        assertThrows(
                DuplicatePaymentException.class,
                () -> paymentService.createPayment(7L, 20L)
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void getPayment_shouldReturnPayment_whenPaymentBelongsToUser() {
        Payment payment = payment(1L, 20L, 7L, PaymentStatus.PENDING);

        when(paymentRepository.findByIdAndUserId(1L, 7L))
                .thenReturn(Optional.of(payment));

        PaymentResponse response = paymentService.getPayment(7L, 1L);

        assertEquals(1L, response.id());
        assertEquals(20L, response.orderId());
        assertEquals(7L, response.userId());
        assertEquals(PaymentStatus.PENDING, response.status());
        verify(paymentRepository).findByIdAndUserId(1L, 7L);
    }

    @Test
    void getPayment_shouldThrowException_whenPaymentDoesNotExist() {
        when(paymentRepository.findByIdAndUserId(1L, 7L))
                .thenReturn(Optional.empty());

        assertThrows(
                PaymentNotFoundException.class,
                () -> paymentService.getPayment(7L, 1L)
        );
    }

    @Test
    void completePayment_shouldMarkPaymentPaid_confirmOrderAndClearCart() {
        Payment payment = payment(1L, 20L, 7L, PaymentStatus.PENDING);

        when(paymentRepository.findByIdAndUserId(1L, 7L))
                .thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        PaymentResponse response =
                paymentService.completePayment(7L, 1L);

        assertEquals(PaymentStatus.PAID, payment.getStatus());
        assertEquals(PaymentStatus.PAID, response.status());
        verify(paymentRepository).save(payment);
        verify(orderClient).updateOrderStatus(7L, 20L, "CONFIRMED");
        verify(cartClient).clearCart(7L);
    }

    @Test
    void completePayment_shouldThrowException_whenPaymentIsNotPending() {
        Payment payment = payment(1L, 20L, 7L, PaymentStatus.PAID);

        when(paymentRepository.findByIdAndUserId(1L, 7L))
                .thenReturn(Optional.of(payment));

        assertThrows(
                InvalidPaymentStateException.class,
                () -> paymentService.completePayment(7L, 1L)
        );

        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(orderClient, cartClient);
    }

    @Test
    void failedPayment_shouldMarkFailedAndRestoreInventory() {
        Payment payment = payment(1L, 20L, 7L, PaymentStatus.PENDING);
        OrderResponse order = pendingOrder(20L);

        when(paymentRepository.findByIdAndUserId(1L, 7L))
                .thenReturn(Optional.of(payment));
        when(orderClient.getOrder(7L, 20L)).thenReturn(order);
        when(paymentRepository.save(payment)).thenReturn(payment);

        PaymentResponse response =
                paymentService.failedPayment(7L, 1L);

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertEquals(PaymentStatus.FAILED, response.status());

        ArgumentCaptor<InventoryRestoreRequest> captor =
                ArgumentCaptor.forClass(InventoryRestoreRequest.class);
        verify(inventoryClient).restoreStocks(captor.capture());
        assertEquals(1, captor.getValue().items().size());
        assertEquals(3L, captor.getValue().items().get(0).productId());
        assertEquals(2, captor.getValue().items().get(0).quantity());

        verify(paymentRepository).save(payment);
        verify(orderClient).updateOrderStatus(7L, 20L, "CANCELLED");
        verifyNoInteractions(cartClient);
    }

    @Test
    void failedPayment_shouldThrowException_whenPaymentIsNotPending() {
        Payment payment = payment(1L, 20L, 7L, PaymentStatus.PAID);

        when(paymentRepository.findByIdAndUserId(1L, 7L))
                .thenReturn(Optional.of(payment));

        assertThrows(
                InvalidPaymentStateException.class,
                () -> paymentService.failedPayment(7L, 1L)
        );

        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(orderClient, inventoryClient, cartClient);
    }

    private Payment payment(
            Long id,
            Long orderId,
            Long userId,
            PaymentStatus status) {

        Payment payment = new Payment();
        payment.setId(id);
        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setAmount(BigDecimal.valueOf(200.0));
        payment.setStatus(status);
        payment.setProviderPaymentId("FAKE-PAYMENT-12345678");
        payment.setCreatedAt(Instant.now());
        return payment;
    }

    private OrderResponse pendingOrder(Long orderId) {
        return new OrderResponse(
                orderId,
                7L,
                10L,
                BigDecimal.valueOf(200.0),
                "PENDING",
                List.of(new OrderItemResponse(1L, 3L, 2))
        );
    }
}
