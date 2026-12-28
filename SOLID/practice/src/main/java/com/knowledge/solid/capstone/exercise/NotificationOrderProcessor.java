package com.knowledge.solid.capstone.exercise;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BÀI TẬP TỔNG HỢP (CAPSTONE) — REFACTOR ĐỦ CẢ 5 NGUYÊN TẮC S-O-L-I-D!
 *
 * Bối cảnh:
 * Một hệ thống xử lý đơn hàng e-commerce được viết vội trong duy nhất 1 file/nhóm class dính chặt nhau.
 * Đoạn code dưới đây cố tình vi phạm CẢ 5 nguyên tắc SOLID:
 *
 * - Vi phạm S (SRP): NotificationOrderProcessor vừa tính giảm giá, vừa lưu đơn hàng, vừa gửi thông báo, vừa xuất tóm tắt.
 * - Vi phạm O (OCP): Chuỗi if-else cứng theo customerTier ("REGULAR", "VIP") và channel ("EMAIL", "SMS").
 * - Vi phạm L (LSP): DigitalOrder kế thừa PhysicalOrder nhưng ném UnsupportedOperationException khi gọi getShippingAddress().
 * - Vi phạm I (ISP): Interface OrderNotifier ép mọi kênh phải implement cả sendEmail(), sendSms(), sendPush().
 * - Vi phạm D (DIP): NotificationOrderProcessor tự `new InMemoryStore()` và `new ConsoleEmailNotifier()` bên trong.
 *
 * NHIỆM VỤ CỦA BẠN:
 * 1. Đọc kỹ NotificationOrderProcessorTest.java để nắm toàn bộ hành vi nghiệp vụ cần bảo toàn.
 * 2. Refactor toàn bộ package `capstone.exercise` để khắc phục lần lượt cả 5 vi phạm S-O-L-I-D:
 *    - Tách model đơn hàng không vi phạm LSP (Order chung + ShippableOrder cho đơn vật lý).
 *    - Tách DiscountPolicy tuân thủ OCP.
 *    - Tách OrderNotifier thành abstraction gọn gàng (ISP + OCP).
 *    - Tách OrderRepository & OrderSummaryFormatter (SRP).
 *    - Tiêm các dependency qua constructor vào OrderProcessingService (DIP).
 * 3. Cập nhật NotificationOrderProcessorTest (và viết thêm test chứng minh khả năng mở rộng) -> mvn test xanh 100%!
 */
public class NotificationOrderProcessor {

    // Vi phạm DIP: tự new chi tiết cụ thể bên trong
    private final InMemoryStore store = new InMemoryStore();
    private final ConsoleEmailNotifier emailNotifier = new ConsoleEmailNotifier();

    public String processOrder(PhysicalOrder order, String customerTier, String notificationChannel) {
        // Vi phạm OCP & SRP: tính giảm giá bằng if-else cứng
        double discountRate;
        if ("REGULAR".equals(customerTier)) {
            discountRate = 0.0;
        } else if ("VIP".equals(customerTier)) {
            discountRate = 0.15;
        } else {
            throw new IllegalArgumentException("Unknown customer tier: " + customerTier);
        }

        double finalAmount = order.getSubtotal() * (1 - discountRate);

        // Vi phạm LSP nếu order thực chất là DigitalOrder và gọi getShippingAddress()!
        String destination = (order instanceof DigitalOrder)
                ? "DIGITAL_DELIVERY"
                : order.getShippingAddress();

        // Vi phạm SRP: lưu trữ trực tiếp
        String record = order.getId() + "|" + destination + "|" + String.format("%.0f", finalAmount);
        store.save(record);

        // Vi phạm OCP & ISP: rẽ nhánh kênh gửi thông báo
        String message = "Order " + order.getId() + " confirmed. Final amount: " + String.format("%.0f", finalAmount);
        if ("EMAIL".equals(notificationChannel)) {
            return emailNotifier.sendEmail(order.getCustomerContact(), message);
        } else if ("SMS".equals(notificationChannel)) {
            return "SMS_TO[" + order.getCustomerContact() + "]: " + message;
        } else {
            throw new IllegalArgumentException("Unsupported notification channel: " + notificationChannel);
        }
    }

    public List<String> getSavedOrders() {
        return store.findAll();
    }

    // --- Các lớp nội bộ thể hiện rõ các lỗi LSP, ISP, DIP ---

    public static class PhysicalOrder {
        private final String id;
        private final String customerContact;
        private final double subtotal;
        private final String shippingAddress;

        public PhysicalOrder(String id, String customerContact, double subtotal, String shippingAddress) {
            this.id = id;
            this.customerContact = customerContact;
            this.subtotal = subtotal;
            this.shippingAddress = shippingAddress;
        }

        public String getId() {
            return id;
        }

        public String getCustomerContact() {
            return customerContact;
        }

        public double getSubtotal() {
            return subtotal;
        }

        public String getShippingAddress() {
            return shippingAddress;
        }
    }

    /**
     * Vi phạm LSP: DigitalOrder (ebook, khóa học online) không có địa chỉ giao hàng vật lý
     * nhưng vẫn kế thừa PhysicalOrder và ném UnsupportedOperationException!
     */
    public static class DigitalOrder extends PhysicalOrder {
        public DigitalOrder(String id, String customerContact, double subtotal) {
            super(id, customerContact, subtotal, null);
        }

        @Override
        public String getShippingAddress() {
            throw new UnsupportedOperationException("Digital order has no physical shipping address");
        }
    }

    /**
     * Vi phạm ISP: Fat interface ép mọi notifier phải cài đặt cả 3 kênh.
     */
    public interface OrderNotifier {
        String sendEmail(String to, String body);
        String sendSms(String phone, String body);
        String sendPush(String deviceToken, String body);
    }

    public static class ConsoleEmailNotifier implements OrderNotifier {
        @Override
        public String sendEmail(String to, String body) {
            return "EMAIL_TO[" + to + "]: " + body;
        }

        @Override
        public String sendSms(String phone, String body) {
            throw new UnsupportedOperationException("Email notifier does not support SMS");
        }

        @Override
        public String sendPush(String deviceToken, String body) {
            throw new UnsupportedOperationException("Email notifier does not support Push");
        }
    }

    public static class InMemoryStore {
        private final List<String> records = new ArrayList<>();

        public void save(String record) {
            records.add(record);
        }

        public List<String> findAll() {
            return Collections.unmodifiableList(records);
        }
    }
}
