package com.knowledge.cleancode.ch01_naming.exercise;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bộ Unit Test bảo vệ logic cho bài tập OrderProc.
 * Khi bạn refactor OrderProc, hãy giữ (hoặc cập nhật tên gọi) để tất cả test case này đều PASS.
 */
class OrderProcTest {

    private final OrderProc processor = new OrderProc();

    @Test
    void regularCustomerBelowFreeShippingThresholdShouldPayStandardShipping() {
        double[] prices = {100_000, 150_000};

        double total = processor.calc(prices, 0, false);

        // 250_000 + 30_000 (standard shipping)
        assertEquals(280_000, total, 0.01);
    }

    @Test
    void memberCustomerShouldReceiveFivePercentDiscount() {
        double[] prices = {200_000, 200_000};

        double total = processor.calc(prices, 1, false);

        // 400_000 - 5% (20_000) = 380_000; < 500_000 => + 30_000 shipping
        assertEquals(410_000, total, 0.01);
    }

    @Test
    void vipCustomerMeetingFreeShippingThresholdShouldNotPayStandardShipping() {
        double[] prices = {400_000, 200_000};

        double total = processor.calc(prices, 2, false);

        // 600_000 - 15% (90_000) = 510_000; >= 500_000 => free standard shipping
        assertEquals(510_000, total, 0.01);
    }

    @Test
    void expressDeliveryFeeShouldAlwaysBeAddedEvenWhenStandardShippingIsFree() {
        double[] prices = {600_000};

        double total = processor.calc(prices, 0, true);

        // 600_000 + 0 (free standard) + 20_000 (express)
        assertEquals(620_000, total, 0.01);
    }

    @Test
    void shouldBeEligibleForSpecialCouponWhenNotBlockedAndMeetsMinimums() {
        boolean eligible = processor.chk(Set.of("BOOK", "PEN"), 300_000, false);
        assertTrue(eligible);
    }

    @Test
    void shouldNotBeEligibleWhenAccountIsBlocked() {
        boolean eligible = processor.chk(Set.of("BOOK", "PEN"), 500_000, true);
        assertFalse(eligible);
    }

    @Test
    void shouldNotBeEligibleWhenLessThanTwoDistinctItemsOrBelowMinimumAmount() {
        assertFalse(processor.chk(Set.of("BOOK"), 500_000, false));
        assertFalse(processor.chk(Set.of("BOOK", "PEN"), 250_000, false));
    }
}
