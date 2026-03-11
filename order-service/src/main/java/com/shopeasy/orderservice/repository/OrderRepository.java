package com.shopeasy.orderservice.repository;

import com.shopeasy.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
    // ↑ Spring generates: SELECT * FROM orders WHERE user_id = ?
}
