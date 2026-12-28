package com.knowledge.patterns.adapter;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        LegacyStripeSdk thirdPartySdk = new LegacyStripeSdk();
        PaymentGateway adaptedGateway = new StripePaymentAdapter(thirdPartySdk);
        CheckoutService checkoutService = new CheckoutService(adaptedGateway);

        PaymentResult ok = checkoutService.checkout("ORD-1001", new BigDecimal("49.99"));
        PaymentResult failed = checkoutService.checkout("ORD-1002", new BigDecimal("20000.00"));

        System.out.println("Order 1 -> " + ok);
        System.out.println("Order 2 -> " + failed);
    }
}
