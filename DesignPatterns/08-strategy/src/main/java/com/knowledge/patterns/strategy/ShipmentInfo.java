package com.knowledge.patterns.strategy;

import java.math.BigDecimal;

public record ShipmentInfo(double weightKg, double distanceKm, BigDecimal orderTotal) {
    public ShipmentInfo {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("weightKg must be positive");
        }
        if (distanceKm < 0) {
            throw new IllegalArgumentException("distanceKm must not be negative");
        }
        if (orderTotal == null || orderTotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("orderTotal must not be negative");
        }
    }
}
