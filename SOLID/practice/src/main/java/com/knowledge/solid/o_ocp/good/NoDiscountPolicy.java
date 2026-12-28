package com.knowledge.solid.o_ocp.good;

public class NoDiscountPolicy implements DiscountPolicy {
    @Override
    public double calculateDiscount(double orderAmount) {
        return 0;
    }
}
