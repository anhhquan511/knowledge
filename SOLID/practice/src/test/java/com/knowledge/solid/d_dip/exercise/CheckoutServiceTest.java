package com.knowledge.solid.d_dip.exercise;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Bộ Unit Test cho bài tập DIP (CheckoutService).
 * Sau khi refactor sang PaymentGateway & AuditLogger và tiêm qua Constructor Injection:
 * - Giữ các test case thanh toán thành công và validate số tiền âm.
 * - Viết thêm test dùng một cổng thanh toán khác (ví dụ MomoPaymentGateway) và Fake AuditLogger!
 */
class CheckoutServiceTest {

    @Test
    void shouldChargeOrderAndWriteAuditLog() {
        CheckoutService checkoutService = new CheckoutService();

        String receipt = checkoutService.checkout("ORD-100", 450_000);

        assertEquals("VNPAY_CHARGED:ORD-100:450000", receipt);
        assertEquals(1, checkoutService.getAuditLogs().size());
        assertEquals(
                "[FILE_LOG] Processed ORD-100 -> VNPAY_CHARGED:ORD-100:450000",
                checkoutService.getAuditLogs().get(0)
        );
    }

    @Test
    void shouldRejectNonPositiveAmount() {
        CheckoutService checkoutService = new CheckoutService();

        assertThrows(IllegalArgumentException.class, () -> checkoutService.checkout("ORD-101", 0));
        assertThrows(IllegalArgumentException.class, () -> checkoutService.checkout("ORD-102", -10_000));
    }
}
