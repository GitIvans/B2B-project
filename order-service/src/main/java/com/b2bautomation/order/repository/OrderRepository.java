package com.b2bautomation.order.repository;

import com.b2bautomation.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByQuoteId(Long quoteId);
}