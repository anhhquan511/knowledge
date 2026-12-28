package com.knowledge.solid.o_ocp.exercise;

/**
 * BÀI TẬP THỰC HÀNH O — OPEN/CLOSED PRINCIPLE (OCP)
 *
 * Bối cảnh nghiệp vụ (Vận chuyển E-commerce):
 * Tính phí giao hàng dựa trên loại dịch vụ (shippingType), cân nặng (weightKg) và khoảng cách (distanceKm).
 *
 * Luật tính phí hiện tại:
 * - "STANDARD": 15_000 + weightKg * 2_000 + distanceKm * 500
 * - "EXPRESS":  30_000 + weightKg * 4_000 + distanceKm * 1_000
 * - "SAME_DAY": 50_000 + weightKg * 5_000 + distanceKm * 1_500
 *
 * VẤN ĐỀ:
 * Mỗi khi công ty hợp tác thêm phương thức giao hàng mới (ví dụ "INTERNATIONAL" hoặc "LOCKER_PICKUP"),
 * ta lại phải sửa trực tiếp chuỗi if-else trong ShippingFeeCalculator!
 *
 * NHIỆM VỤ CỦA BẠN:
 * 1. Tạo interface ShippingStrategy với hàm calculateFee(double weightKg, double distanceKm).
 * 2. Tách từng loại giao hàng thành class riêng (StandardShipping, ExpressShipping, SameDayShipping).
 * 3. Refactor ShippingFeeCalculator để nhận ShippingStrategy (hoặc Map<String, ShippingStrategy>)
 *    sao cho KHÔNG CẦN SỬA ShippingFeeCalculator khi thêm phương thức mới.
 * 4. Tự thêm một chiến lược mới (ví dụ InternationalShipping: 150_000 + weightKg * 25_000)
 *    và viết thêm test trong ShippingFeeCalculatorTest để chứng minh tuân thủ OCP!
 */
public class ShippingFeeCalculator {

    public double calculate(String shippingType, double weightKg, double distanceKm) {
        if (weightKg <= 0 || distanceKm < 0) {
            throw new IllegalArgumentException("Weight must be positive and distance cannot be negative");
        }

        if ("STANDARD".equals(shippingType)) {
            return 15_000 + weightKg * 2_000 + distanceKm * 500;
        } else if ("EXPRESS".equals(shippingType)) {
            return 30_000 + weightKg * 4_000 + distanceKm * 1_000;
        } else if ("SAME_DAY".equals(shippingType)) {
            return 50_000 + weightKg * 5_000 + distanceKm * 1_500;
        }

        throw new IllegalArgumentException("Unsupported shipping type: " + shippingType);
    }
}
