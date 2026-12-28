package com.knowledge.patterns.adapter;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AdapterTest {

    @Test
    void shouldAdaptUsdAmountToStripeCentsSuccessfully() {
        CheckoutService checkoutService = new CheckoutService(new StripePaymentAdapter(new LegacyStripeSdk()));

        PaymentResult result = checkoutService.checkout("ORD-77", new BigDecimal("19.95"));

        assertTrue(result.success());
        assertEquals("ch_usd_ORD-77_1995", result.transactionId());
    }

    @Test
    void shouldTranslateThirdPartyExceptionIntoFailedPaymentResult() {
        CheckoutService checkoutService = new CheckoutService(new StripePaymentAdapter(new LegacyStripeSdk()));

        PaymentResult result = checkoutService.checkout("ORD-88", new BigDecimal("50000.00"));

        assertFalse(result.success());
        assertNull(result.transactionId());
        assertTrue(result.message().contains("Card limit exceeded"));
    }
}
