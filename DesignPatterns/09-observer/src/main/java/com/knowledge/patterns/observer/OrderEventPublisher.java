package com.knowledge.patterns.observer;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subject / Publisher: phát sự kiện đơn hàng cho tất cả các Observer đã đăng ký.
 */
public class OrderEventPublisher {

    private final List<OrderEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(OrderEventListener listener) {
        Objects.requireNonNull(listener, "Listener must not be null");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unsubscribe(OrderEventListener listener) {
        listeners.remove(listener);
    }

    public void updateOrderStatus(String orderId, OrderStatus newStatus) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Objects.requireNonNull(newStatus, "newStatus must not be null");

        OrderEvent event = new OrderEvent(orderId, newStatus, Instant.now());
        for (OrderEventListener listener : listeners) {
            listener.onOrderEvent(event);
        }
    }
}
