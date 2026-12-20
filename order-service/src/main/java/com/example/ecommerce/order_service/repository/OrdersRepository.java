package com.example.ecommerce.order_service.repository;

import com.example.ecommerce.order_service.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdersRepository extends JpaRepository <Orders, Long> {
    List<Orders> findByUserId(Long userId);

    Optional<Orders> findByIdAndUserId(Long id, Long userId);
}
