package com.knowledge.patterns.adapter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Object Adapter: chuyển đổi giao diện giữa PaymentGateway và LegacyStripeSdk.
 */
public class StripePaymentAdapter implements PaymentGateway {

    private final LegacyStripeSdk stripeSdk;

    public StripePaymentAdapter(LegacyStripeSdk stripeSdk) {
        this.stripeSdk = Objects.requireNonNull(stripeSdk, "LegacyStripeSdk must not be null");
    }

    @Override
    public PaymentResult pay(String orderId, BigDecimal amountUsd) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Objects.requireNonNull(amountUsd, "amountUsd must not be null");

        long amountInCents = amountUsd
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        try {
            String chargeId = stripeSdk.makeCharge(amountInCents, "USD", orderId);
            return new PaymentResult(true, chargeId, "Paid via Stripe");
        } catch (RuntimeException ex) {
            return new PaymentResult(false, null, "Stripe error: " + ex.getMessage());
        }
    }
}
