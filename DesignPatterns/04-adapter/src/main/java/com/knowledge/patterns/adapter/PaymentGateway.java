package com.knowledge.patterns.adapter;

import java.math.BigDecimal;

/**
 * Target interface: chuẩn giao tiếp thanh toán thống nhất trong hệ thống của chúng ta.
 */
public interface PaymentGateway {
    PaymentResult pay(String orderId, BigDecimal amountUsd);
}
