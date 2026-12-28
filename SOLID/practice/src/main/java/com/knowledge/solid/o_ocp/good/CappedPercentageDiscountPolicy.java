package com.knowledge.solid.o_ocp.good;

public class CappedPercentageDiscountPolicy implements DiscountPolicy {

    private final double rate;
    private final double maxDiscount;

    public CappedPercentageDiscountPolicy(double rate, double maxDiscount) {
        this.rate = rate;
        this.maxDiscount = maxDiscount;
    }

    @Override
    public double calculateDiscount(double orderAmount) {
        return Math.min(orderAmount * rate, maxDiscount);
    }
}
