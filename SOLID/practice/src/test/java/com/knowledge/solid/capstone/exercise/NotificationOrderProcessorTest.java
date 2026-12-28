package com.knowledge.solid.capstone.exercise;

import com.knowledge.solid.capstone.exercise.NotificationOrderProcessor.ConsoleEmailNotifier;
import com.knowledge.solid.capstone.exercise.NotificationOrderProcessor.DigitalOrder;
import com.knowledge.solid.capstone.exercise.NotificationOrderProcessor.PhysicalOrder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Bộ Unit Test cho Bài tập Tổng hợp (Capstone — cả 5 nguyên tắc S-O-L-I-D).
 *
 * Hãy dùng các test case nghiệp vụ này làm lưới an toàn khi bạn thiết kế lại toàn bộ package `capstone.exercise`:
 * 1. Đơn hàng vật lý (PhysicalOrder) của khách VIP được giảm 15%, lưu địa chỉ giao hàng và gửi Email.
 * 2. Đơn hàng số (DigitalOrder) của khách REGULAR không giảm giá, lưu DIGITAL_DELIVERY và gửi SMS.
 * 3. Loại bỏ các thiết kế vi phạm LSP (DigitalOrder.getShippingAddress ném lỗi) và ISP (ConsoleEmailNotifier.sendSms ném lỗi).
 */
class NotificationOrderProcessorTest {

    @Test
    void shouldProcessVipPhysicalOrderAndSendEmail() {
        NotificationOrderProcessor processor = new NotificationOrderProcessor();
        PhysicalOrder order = new PhysicalOrder("ORD-01", "vip@example.com", 1_000_000, "123 Le Loi, HCM");

        String notification = processor.processOrder(order, "VIP", "EMAIL");

        assertEquals("EMAIL_TO[vip@example.com]: Order ORD-01 confirmed. Final amount: 850000", notification);
        assertEquals(1, processor.getSavedOrders().size());
        assertEquals("ORD-01|123 Le Loi, HCM|850000", processor.getSavedOrders().get(0));
    }

    @Test
    void shouldProcessRegularDigitalOrderAndSendSms() {
        NotificationOrderProcessor processor = new NotificationOrderProcessor();
        DigitalOrder order = new DigitalOrder("ORD-02", "0909123456", 300_000);

        String notification = processor.processOrder(order, "REGULAR", "SMS");

        assertEquals("SMS_TO[0909123456]: Order ORD-02 confirmed. Final amount: 300000", notification);
        assertEquals(1, processor.getSavedOrders().size());
        assertEquals("ORD-02|DIGITAL_DELIVERY|300000", processor.getSavedOrders().get(0));
    }

    @Test
    void demonstratesCurrentLspAndIspSmellsBeforeRefactoring() {
        DigitalOrder digitalOrder = new DigitalOrder("ORD-03", "user@example.com", 200_000);
        ConsoleEmailNotifier emailNotifier = new ConsoleEmailNotifier();

        // TODO (Sau khi refactor Capstone): Xóa 2 smell này bằng cách tách phân cấp Order (LSP) và tách Notifier (ISP)!
        assertThrows(UnsupportedOperationException.class, digitalOrder::getShippingAddress);
        assertThrows(UnsupportedOperationException.class, () -> emailNotifier.sendSms("0909", "hi"));
    }
}
