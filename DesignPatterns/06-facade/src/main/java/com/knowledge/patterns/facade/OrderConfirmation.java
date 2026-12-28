package com.knowledge.patterns.facade;

public record OrderConfirmation(
        boolean success,
        String trackingCode,
        String message
) {
}
