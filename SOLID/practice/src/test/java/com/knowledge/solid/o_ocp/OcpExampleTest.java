package com.knowledge.solid.o_ocp;

import com.knowledge.solid.o_ocp.bad.BadDiscountCalculator;
import com.knowledge.solid.o_ocp.good.CappedPercentageDiscountPolicy;
import com.knowledge.solid.o_ocp.good.DiscountPolicy;
import com.knowledge.solid.o_ocp.good.NoDiscountPolicy;
import com.knowledge.solid.o_ocp.good.OrderPricingService;
import com.knowledge.solid.o_ocp.good.PercentageDiscountPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OcpExampleTest {

    @Test
    void goodDesignAllowsAddingNewDiscountPolicyWithoutModifyingPricingService() {
        OrderPricingService pricingService = new OrderPricingService();

        assertEquals(1_000_000, pricingService.calculateFinalPrice(1_000_000, new NoDiscountPolicy()), 0.01);
        assertEquals(850_000, pricingService.calculateFinalPrice(1_000_000, new PercentageDiscountPolicy(0.15)), 0.01);
        assertEquals(1_500_000, pricingService.calculateFinalPrice(2_000_000, new CappedPercentageDiscountPolicy(0.30, 500_000)), 0.01);

        // Mở rộng thêm chính sách mới ngay tại đây mà KHÔNG sửa OrderPricingService!
        DiscountPolicy fixedVoucherPolicy = orderAmount -> orderAmount >= 500_000 ? 100_000 : 0;
        assertEquals(500_000, pricingService.calculateFinalPrice(600_000, fixedVoucherPolicy), 0.01);
    }

    @Test
    void badCalculatorRequiresEditingSourceCodeForEveryNewDiscountType() {
        BadDiscountCalculator badCalculator = new BadDiscountCalculator();
        assertEquals(150_000, badCalculator.calculateDiscount("VIP", 1_000_000), 0.01);
        assertEquals(500_000, badCalculator.calculateDiscount("BLACK_FRIDAY", 2_000_000), 0.01);
    }
}
