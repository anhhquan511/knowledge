package com.knowledge.solid.o_ocp.bad;

/**
 * VÍ DỤ VI PHẠM OCP (Open/Closed Principle):
 * Mỗi khi công ty thêm một loại giảm giá mới (ví dụ TET_HOLIDAY, NEW_USER...),
 * ta phải mở file này và sửa thêm nhánh else-if trực tiếp vào code cũ.
 */
public class BadDiscountCalculator {

    public double calculateDiscount(String discountType, double orderAmount) {
        if ("NONE".equals(discountType)) {
            return 0;
        } else if ("MEMBER".equals(discountType)) {
            return orderAmount * 0.05;
        } else if ("VIP".equals(discountType)) {
            return orderAmount * 0.15;
        } else if ("BLACK_FRIDAY".equals(discountType)) {
            return Math.min(orderAmount * 0.30, 500_000);
        }
        throw new IllegalArgumentException("Unsupported discount type: " + discountType);
    }
}
