package com.knowledge.patterns.adapter;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Client: chỉ biết đến PaymentGateway, hoàn toàn độc lập với LegacyStripeSdk.
 */
public class CheckoutService {

    private final PaymentGateway paymentGateway;

    public CheckoutService(PaymentGateway paymentGateway) {
        this.paymentGateway = Objects.requireNonNull(paymentGateway, "PaymentGateway must not be null");
    }

    public PaymentResult checkout(String orderId, BigDecimal amountUsd) {
        return paymentGateway.pay(orderId, amountUsd);
    }
}
