package com.knowledge.solid.o_ocp.exercise;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Bộ Unit Test bảo vệ hành vi cho bài tập OCP (ShippingFeeCalculator).
 * Sau khi refactor sang ShippingStrategy, hãy viết thêm test chứng minh bạn có thể
 * thêm phương thức vận chuyển mới (ví dụ InternationalShipping) mà không sửa ShippingFeeCalculator.
 */
class ShippingFeeCalculatorTest {

    private final ShippingFeeCalculator calculator = new ShippingFeeCalculator();

    @Test
    void shouldCalculateStandardShippingFee() {
        // 15_000 + 2 * 2_000 + 10 * 500 = 24_000
        assertEquals(24_000, calculator.calculate("STANDARD", 2.0, 10.0), 0.01);
    }

    @Test
    void shouldCalculateExpressShippingFee() {
        // 30_000 + 2 * 4_000 + 10 * 1_000 = 48_000
        assertEquals(48_000, calculator.calculate("EXPRESS", 2.0, 10.0), 0.01);
    }

    @Test
    void shouldCalculateSameDayShippingFee() {
        // 50_000 + 2 * 5_000 + 10 * 1_500 = 75_000
        assertEquals(75_000, calculator.calculate("SAME_DAY", 2.0, 10.0), 0.01);
    }

    @Test
    void shouldRejectInvalidWeightOrUnsupportedShippingType() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("STANDARD", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("DRONE", 1.5, 5));
    }
}
