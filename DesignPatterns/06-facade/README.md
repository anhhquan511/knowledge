# 06. Facade Pattern

- **Nhóm:** Structural (Cấu trúc)
- **Mục đích:** Cung cấp một **interface đơn giản, thống nhất** đứng trước một tập hợp nhiều subsystem phức tạp, giúp client dễ sử dụng và giảm phụ thuộc trực tiếp vào chi tiết bên trong.

---

## 1. Vấn đề đặt ra

Khi khách hàng nhấn nút **Đặt hàng (Place Order)** trên một hệ thống thương mại điện tử, phía sau phải điều phối hàng loạt bước:
1. `InventoryService`: Kiểm tra và giữ chỗ tồn kho (`reserveStock`).
2. `PaymentService`: Trừ tiền từ tài khoản/thẻ; nếu lỗi thì phải hoàn lại tồn kho (`releaseStock`).
3. `ShippingService`: Tạo mã vận đơn giao hàng.
4. `NotificationService`: Gửi email xác nhận cho khách.

Nếu để Controller hay nhiều nơi khác tự gọi lần lượt 4 service trên:
- Code lặp đi lặp lại, rất dễ quên bước rollback tồn kho khi thanh toán thất bại.
- Client bị phụ thuộc chặt vào 4 subsystem (vi phạm *Law of Demeter*).

---

## 2. Giải pháp của Facade

Tạo lớp `OrderFacade` cung cấp đúng 1 phương thức rõ ràng `placeOrder(OrderRequest)` để che giấu toàn bộ quy trình điều phối và xử lý bù trừ (rollback) bên dưới.

```mermaid
classDiagram
    class Client
    class OrderFacade {
        -InventoryService inventory
        -PaymentService payment
        -ShippingService shipping
        -NotificationService notification
        +placeOrder(request) OrderConfirmation
    }
    class InventoryService
    class PaymentService
    class ShippingService
    class NotificationService

    Client --> OrderFacade
    OrderFacade --> InventoryService
    OrderFacade --> PaymentService
    OrderFacade --> ShippingService
    OrderFacade --> NotificationService
```

---

## 3. Phân biệt nhanh: Facade vs Adapter

- **Adapter:** Làm cho một interface cũ khớp với một interface khác đã định trước (thường bọc 1 object).
- **Facade:** Tạo ra một **interface mới đơn giản hơn** để điều phối nhiều subsystem (thường bọc nhiều class/service).

---

## 4. Khi nào nên dùng & lưu ý

### Nên dùng khi:
- Cần một điểm vào đơn giản cho một nghiệp vụ phức tạp gồm nhiều bước phối hợp.
- Muốn phân tầng hệ thống rõ ràng (ví dụ Application Service / Orchestrator đứng trước các domain service hoặc SDK phức tạp).

### Lưu ý:
- **Tránh biến Facade thành "God Object"**: Facade chỉ nên **điều phối** các subsystem, không ôm luôn chi tiết nghiệp vụ phức tạp của từng subsystem.
- Client nâng cao vẫn có thể gọi trực tiếp subsystem nếu thực sự cần tùy biến sâu.

---

## 5. Ví dụ thực tế trong Java / Spring

- **SLF4J** (*Simple Logging Facade for Java*) — mặt tiền chung che giấu Logback, Log4j2, JUL.
- Spring `JdbcTemplate` — che giấu việc mở Connection, tạo PreparedStatement, đọc ResultSet và đóng tài nguyên.
- Các lớp Application Service / Use Case trong Spring Boot điều phối nhiều Repository/Service.

---

## 6. Cấu trúc code trong thư mục này

- `OrderRequest.java`, `OrderConfirmation.java`: `record` dữ liệu đầu vào / đầu ra.
- `InventoryService.java`, `PaymentService.java`, `ShippingService.java`, `NotificationService.java`: 4 subsystem độc lập.
- `OrderFacade.java`: Facade điều phối đặt hàng (có xử lý hoàn tồn kho khi thanh toán thất bại).
- `Main.java` & `FacadeTest.java`: Demo và Unit Test cho cả 3 kịch bản (thành công, hết hàng, thanh toán lỗi & rollback kho).
