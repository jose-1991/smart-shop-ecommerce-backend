package com.smartshop.repository;

import com.smartshop.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Order> findByTrackingNumber(String trackingNumber);
    Optional<Order> findByIdAndUserId(Long id, Long userId);
}
