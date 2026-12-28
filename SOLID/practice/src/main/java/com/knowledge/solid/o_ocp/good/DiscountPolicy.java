package com.knowledge.solid.o_ocp.good;

/**
 * Abstraction ổn định cho mọi chính sách giảm giá.
 * Muốn thêm chính sách mới -> tạo class mới implement interface này.
 */
public interface DiscountPolicy {
    double calculateDiscount(double orderAmount);
}
