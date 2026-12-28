package com.knowledge.patterns.facade;

import java.math.BigDecimal;

public record OrderRequest(
        String customerEmail,
        String productSku,
        int quantity,
        BigDecimal totalAmount,
        String shippingAddress
) {
}
