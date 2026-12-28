# 08. Strategy Pattern

- **Nhóm:** Behavioral (Hành vi)
- **Mục đích:** Định nghĩa một họ các thuật toán/chính sách, đóng gói từng thuật toán vào một class riêng có chung interface, giúp **hoán đổi linh hoạt lúc chạy (runtime)** mà không cần sửa code gọi chúng.

---

## 1. Vấn đề đặt ra

Khi tính phí vận chuyển cho đơn hàng, nhiều dự án bắt đầu bằng một khối `if-else` / `switch`:
```java
if ("STANDARD".equals(type)) { ... }
else if ("EXPRESS".equals(type)) { ... }
else if ("SAME_DAY".equals(type)) { ... }
else if ("INTERNATIONAL".equals(type)) { ... }
```
Mỗi khi có chính sách vận chuyển mới (hoặc chiến dịch miễn phí ship cuối tuần), bạn phải mở class tính phí ra sửa trực tiếp — làm class phình to, khó test độc lập và vi phạm **Open/Closed Principle (OCP)**.

---

## 2. Giải pháp của Strategy

- Tách mỗi công thức tính phí ra thành một class riêng cài đặt `@FunctionalInterface ShippingFeeStrategy`.
- Lớp ngữ cảnh `ShippingCalculator` (**Context**) chỉ phụ thuộc vào interface `ShippingFeeStrategy`, nhận chiến lược qua constructor hoặc thay đổi lúc chạy qua `setStrategy(...)`.
- Nhờ `@FunctionalInterface`, trong Java 8+/17 bạn còn có thể truyền **Lambda** cho các chiến lược ngắn gọn (ví dụ chiến dịch khuyến mãi tạm thời)!

```mermaid
classDiagram
    class ShippingCalculator {
        -ShippingFeeStrategy strategy
        +setStrategy(strategy) void
        +calculateFee(shipment) BigDecimal
    }
    class ShippingFeeStrategy {
        <<FunctionalInterface>>
        +calculate(shipment) BigDecimal
    }
    class StandardShippingStrategy
    class ExpressShippingStrategy
    class SameDayShippingStrategy

    ShippingCalculator --> ShippingFeeStrategy
    ShippingFeeStrategy <|.. StandardShippingStrategy
    ShippingFeeStrategy <|.. ExpressShippingStrategy
    ShippingFeeStrategy <|.. SameDayShippingStrategy
```

---

## 3. Khi nào nên dùng & khi nào nên tránh

### Nên dùng khi:
- Có nhiều cách thức/thuật toán khác nhau để giải quyết cùng một bài toán (tính phí ship, giảm giá, thuế, xuất file PDF/CSV/Excel, xác thực).
- Muốn loại bỏ các khối `if-else` / `switch-case` phân nhánh theo loại hành vi.
- Cần đổi hành vi của đối tượng lúc chạy (*runtime*).

### Tránh lạm dụng khi:
- Chỉ có 1–2 nhánh cực kỳ đơn giản và không bao giờ thay đổi → đừng tạo thêm nhiều class không cần thiết; có thể dùng Lambda ngắn gọn hoặc `if-else` rõ ràng.

---

## 4. Ví dụ thực tế trong Java / Spring

- `java.util.Comparator<T>` truyền vào `List.sort(Comparator)` hoặc `Collections.sort(...)`.
- `java.util.function.Predicate<T>`, `Function<T, R>` trong Stream API.
- Spring: Tiêm `Map<String, PaymentStrategy>` hoặc `List<DiscountStrategy>` tự động bằng Dependency Injection.

---

## 5. Cấu trúc code trong thư mục này

- `ShipmentInfo.java`: `record` chứa cân nặng (`weightKg`), khoảng cách (`distanceKm`) và tổng tiền đơn hàng (`orderTotal`).
- `ShippingFeeStrategy.java`: `@FunctionalInterface` định nghĩa hợp đồng tính phí.
- `StandardShippingStrategy.java`, `ExpressShippingStrategy.java`, `SameDayShippingStrategy.java`: Các chiến lược cụ thể.
- `ShippingCalculator.java`: Context cho phép hoán đổi chiến lược lúc chạy.
- `Main.java` & `StrategyTest.java`: Demo & test từng chiến lược, đổi chiến lược runtime, và dùng Lambda làm strategy tùy chỉnh.
