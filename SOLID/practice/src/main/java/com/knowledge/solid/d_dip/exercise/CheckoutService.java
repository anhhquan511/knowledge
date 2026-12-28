package com.knowledge.solid.d_dip.exercise;

import java.util.List;

/**
 * BÀI TẬP THỰC HÀNH D — DEPENDENCY INVERSION PRINCIPLE (DIP)
 *
 * VẤN ĐỀ:
 * CheckoutService (module cấp cao chứa nghiệp vụ thanh toán) đang tự `new VnPayPaymentGateway()`
 * và `new FileAuditLogger()` bên trong!
 * -> Không thể đổi sang MoMo/Stripe mà không sửa CheckoutService.
 * -> Không thể truyền Fake/Mock vào khi viết Unit Test.
 *
 * NHIỆM VỤ CỦA BẠN:
 * 1. Tạo hai abstraction:
 *    - PaymentGateway { String charge(String orderId, double amount); }
 *    - AuditLogger { void log(String message); }
 * 2. Cho VnPayPaymentGateway implement PaymentGateway và FileAuditLogger implement AuditLogger.
 * 3. Refactor CheckoutService để nhận PaymentGateway và AuditLogger qua Constructor Injection.
 * 4. Tạo thêm một cổng thanh toán mới (ví dụ MomoPaymentGateway) và viết test trong
 *    CheckoutServiceTest chứng minh CheckoutService hoạt động với cả VNPay, MoMo và Fake logger!
 */
public class CheckoutService {

    private final VnPayPaymentGateway paymentGateway = new VnPayPaymentGateway();
    private final FileAuditLogger auditLogger = new FileAuditLogger();

    public String checkout(String orderId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Checkout amount must be positive");
        }

        String receipt = paymentGateway.charge(orderId, amount);
        auditLogger.writeLog("Processed " + orderId + " -> " + receipt);
        return receipt;
    }

    public List<String> getAuditLogs() {
        return auditLogger.getEntries();
    }
}
