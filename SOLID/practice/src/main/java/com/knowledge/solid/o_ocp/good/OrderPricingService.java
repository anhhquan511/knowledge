package com.knowledge.solid.o_ocp.good;

/**
 * Đóng để sửa đổi, mở để mở rộng:
 * OrderPricingService hoạt động với bất kỳ DiscountPolicy mới nào mà không cần sửa code bên trong.
 */
public class OrderPricingService {

    public double calculateFinalPrice(double orderAmount, DiscountPolicy discountPolicy) {
        double discount = discountPolicy.calculateDiscount(orderAmount);
        return Math.max(0, orderAmount - discount);
    }
}
