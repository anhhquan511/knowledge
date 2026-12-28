package com.knowledge.solid.o_ocp.good;

public class PercentageDiscountPolicy implements DiscountPolicy {

    private final double rate;

    public PercentageDiscountPolicy(double rate) {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 1");
        }
        this.rate = rate;
    }

    @Override
    public double calculateDiscount(double orderAmount) {
        return orderAmount * rate;
    }
}
