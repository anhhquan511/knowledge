package com.knowledge.solid.d_dip.good;

import java.util.Optional;

/**
 * Abstraction do tầng nghiệp vụ định nghĩa — không lộ chi tiết SQL hay JDBC.
 */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(String orderId);
}
