package com.knowledge.patterns.observer;

import java.time.Instant;

public record OrderEvent(String orderId, OrderStatus status, Instant occurredAt) {
}
