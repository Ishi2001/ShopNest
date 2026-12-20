package com.example.ecommerce.payment_service.repository;

import com.example.ecommerce.payment_service.entity.Payment;
import jakarta.persistence.criteria.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment,Long> {

    Optional<Payment> findByOrderId(Long orderId);

    Optional<Payment> findByIdAndUserId(
            Long id,
            Long userId
    );

    boolean existsByOrderId(Long orderId);


}
