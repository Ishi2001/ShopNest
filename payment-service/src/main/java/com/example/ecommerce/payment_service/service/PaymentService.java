package com.example.ecommerce.payment_service.service;

import com.example.ecommerce.payment_service.clients.InventoryClient;
import com.example.ecommerce.payment_service.clients.OrderClient;
import com.example.ecommerce.payment_service.clients.CartClient;
import com.example.ecommerce.payment_service.dto.InventoryRestoreItem;
import com.example.ecommerce.payment_service.dto.InventoryRestoreRequest;
import com.example.ecommerce.payment_service.dto.OrderResponse;
import com.example.ecommerce.payment_service.dto.PaymentResponse;
import com.example.ecommerce.payment_service.entity.Payment;
import com.example.ecommerce.payment_service.entity.PaymentStatus;
import com.example.ecommerce.payment_service.exception.DuplicatePaymentException;
import com.example.ecommerce.payment_service.exception.InvalidPaymentStateException;
import com.example.ecommerce.payment_service.exception.OrderNotFoundException;
import com.example.ecommerce.payment_service.exception.PaymentNotFoundException;
import com.example.ecommerce.payment_service.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final CartClient cartClient;
    private final InventoryClient inventoryClient;

    public PaymentResponse createPayment(Long userId, Long orderId) {

        OrderResponse order = orderClient.getOrder(userId,orderId);
        if (order == null) {
            throw new OrderNotFoundException(
                    "Order not found with id: " + orderId
            );
        }
        if (order.totalPrice() == null) {
            throw new InvalidPaymentStateException(
                    "Order amount is missing"
            );
        }

        if (order.orderStatus() == null ||
                !"PENDING".equalsIgnoreCase(
                        order.orderStatus())) {

            throw new InvalidPaymentStateException(
                    "Only pending orders can be paid"
            );
        }

        if (paymentRepository.existsByOrderId(orderId)) {
            throw new DuplicatePaymentException(
                    "Payment already exists for this order"
            );
        }

        Payment payment = new Payment();

        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setAmount(order.totalPrice());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setProviderPaymentId(
                "FAKE-PAYMENT-" +
                        UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
        );
        payment.setCreatedAt(Instant.now());

        Payment savedPayment =
                paymentRepository.save(payment);

        return toResponse(savedPayment);

    }
    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getProviderPaymentId(),
                payment.getCreatedAt()
        );
    }
    public PaymentResponse getPayment(
            Long userId,
            Long paymentId) {

        Payment payment = paymentRepository
                .findByIdAndUserId(paymentId, userId)
                .orElseThrow(() ->
                        new PaymentNotFoundException("Payment not found"));

        return toResponse(payment);
    }
    @Transactional
    public PaymentResponse completePayment(Long userId, Long paymentId) {
        Payment payment = paymentRepository
                .findByIdAndUserId(paymentId, userId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new InvalidPaymentStateException(
                    "Payment must be PENDING"
            );
        }

        payment.setStatus(PaymentStatus.PAID);
        Payment savedPayment = paymentRepository.save(payment);

        orderClient.updateOrderStatus(
                userId,
                payment.getOrderId(),
                "CONFIRMED"
        );

        cartClient.clearCart(userId);

        return toResponse(savedPayment);
    }
    @Transactional
    public PaymentResponse failedPayment(Long userId, Long paymentId) {
        Payment payment = paymentRepository
                .findByIdAndUserId(paymentId, userId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new InvalidPaymentStateException(
                    "Payment must be PENDING"
            );
        }

        OrderResponse order = orderClient.getOrder(
                userId,
                payment.getOrderId()
        );

        List<InventoryRestoreItem> items =
                order.items()
                        .stream()
                        .map(item -> new InventoryRestoreItem(
                                item.productId(),
                                item.quantity()
                        ))
                        .toList();

        inventoryClient.restoreStocks(
                new InventoryRestoreRequest(items)
        );


        payment.setStatus(PaymentStatus.FAILED);
        Payment savedPayment = paymentRepository.save(payment);

        orderClient.updateOrderStatus(
                userId,
                payment.getOrderId(),
                "CANCELLED"
        );

        return toResponse(savedPayment);
    }

}
