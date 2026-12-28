package com.knowledge.solid.d_dip.exercise;

/**
 * Chi tiết cấp thấp: Cổng thanh toán VNPay cụ thể.
 */
public class VnPayPaymentGateway {

    public String charge(String orderId, double amount) {
        return "VNPAY_CHARGED:" + orderId + ":" + String.format("%.0f", amount);
    }
}
