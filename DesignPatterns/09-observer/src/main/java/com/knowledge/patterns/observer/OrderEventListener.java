package com.knowledge.patterns.observer;

@FunctionalInterface
public interface OrderEventListener {
    void onOrderEvent(OrderEvent event);
}
