# Bài 5 (D): Dependency Inversion Principle (DIP)

> *"High-level modules should not depend on low-level modules. Both should depend on abstractions. Abstractions should not depend on details. Details should depend on abstractions."* — Robert C. Martin
> *(Module cấp cao không nên phụ thuộc vào module cấp thấp. Cả hai nên phụ thuộc vào **abstraction**.)*

---

## 1. Hiểu đúng bản chất DIP

* **Module cấp cao (High-level module)**: Chứa **luật nghiệp vụ cốt lõi (Business Logic)** — ví dụ `OrderService`, `CheckoutService`, `PayrollService`. Đây là phần giá trị nhất và ổn định nhất của ứng dụng.
* **Module cấp thấp (Low-level module)**: Chứa **chi tiết kỹ thuật / hạ tầng (Details)** — ví dụ `MySqlOrderRepository`, `SmtpEmailSender`, `VnPayGateway`, `FileLogger`. Những thứ này thường xuyên thay đổi theo công nghệ hoặc nhà cung cấp.

### Trước khi áp dụng DIP (Phụ thuộc trực tiếp xuống chi tiết):
```text
OrderService (High-level)  ──►  MySqlOrderRepository (Low-level)
                           ──►  SmtpEmailSender (Low-level)
```
Hậu quả:
* `OrderService` tự `new MySqlOrderRepository()` bên trong → muốn đổi sang PostgreSQL hay MongoDB phải sửa thẳng `OrderService`.
* Muốn viết Unit Test cho `OrderService` mà không gọi database thật và không gửi email thật → **gần như bất khả thi**!

### Sau khi áp dụng DIP (Đảo ngược chiều phụ thuộc):
```text
OrderService (High-level)  ──►  OrderRepository (Abstraction)  ◄──  MySqlOrderRepository (Low-level)
                           ──►  NotificationSender (Abstraction) ◄──  SmtpEmailSender (Low-level)
```
Hãy để ý mũi tên ở `MySqlOrderRepository` đã **đảo ngược** hướng về phía `OrderRepository` (interface do tầng nghiệp vụ định nghĩa)!

---

## 2. Ví dụ đối chiếu (Java 17)

### BAD — Module cấp cao tự `new` chi tiết cụ thể bên trong

```java
public class BadOrderService {
    // Khóa chặt vào MySQL và SMTP ngay bên trong nghiệp vụ!
    private final MySqlOrderDatabase database = new MySqlOrderDatabase();
    private final SmtpEmailClient emailClient = new SmtpEmailClient();

    public String placeOrder(String orderId, String customerEmail, double amount) {
        database.insertRow(orderId, amount);
        return emailClient.sendSmtpEmail(customerEmail, "Order " + orderId + " confirmed");
    }
}
```

### GOOD — Phụ thuộc Abstraction & tiêm qua Constructor (Constructor Injection)

```java
// 1. Các Abstraction do tầng nghiệp vụ định nghĩa
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(String orderId);
}

public interface NotificationSender {
    String send(String recipient, String message);
}

// 2. Module cấp cao chỉ biết đến Abstraction
public class OrderService {
    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;

    public OrderService(OrderRepository orderRepository, NotificationSender notificationSender) {
        this.orderRepository = orderRepository;
        this.notificationSender = notificationSender;
    }

    public String placeOrder(Order order) {
        orderRepository.save(order);
        return notificationSender.send(
                order.customerEmail(),
                "Order " + order.id() + " confirmed: " + order.amount()
        );
    }
}
```

**Lợi ích rõ rệt**:
* Khi chạy thật: truyền `MySqlOrderRepository` + `SmtpNotificationSender` (hoặc để Spring Boot tự inject).
* Khi chạy Unit Test: truyền `InMemoryOrderRepository` + `FakeNotificationSender` (hoặc Mockito mock) → test chạy trong **vài mili-giây**, không cần mạng hay database!
* Khi đổi từ Email sang SMS/Zalo: viết thêm `SmsNotificationSender implements NotificationSender`, **không sửa một dòng nào** trong `OrderService`.

---

## 3. Phân biệt 3 khái niệm rất hay bị nhầm lẫn

| Khái niệm | Bản chất |
|---|---|
| **DIP** (*Dependency Inversion Principle*) | **Nguyên tắc thiết kế**: High-level & Low-level đều phụ thuộc vào Abstraction. |
| **DI** (*Dependency Injection*) | **Kỹ thuật lập trình**: Truyền dependency từ bên ngoài vào (ưu tiên **Constructor Injection**) thay vì tự `new` bên trong class. |
| **IoC Container** (*Inversion of Control*, ví dụ Spring) | **Framework/Công cụ**: Tự động khởi tạo và nối (*wire*) các object giúp bạn theo cấu hình. |

> **Lưu ý**: Bạn có thể áp dụng DIP + DI hoàn toàn bằng **Java thuần** (không cần Spring), như trong toàn bộ project thực hành này!

---

## 4. Checklist tự review DIP

- [ ] Trong class nghiệp vụ (*Service / UseCase*), có từ khóa `new` nào khởi tạo trực tiếp DB, HTTP client, Mailer, Payment Gateway, File writer không?
- [ ] Các dependency đã được truyền vào qua **constructor** (thay vì `new` ẩn bên trong hoặc gọi `static` singleton cứng) chưa?
- [ ] Interface có đang bị "rò rỉ chi tiết hạ tầng" vào chữ ký hàm không? (Ví dụ `OrderRepository` không nên nhận `ResultSet` của JDBC hay ném `SQLException`.)
- [ ] Bạn có thể viết Unit Test cho Service bằng Fake/Stub hoàn toàn trong RAM mà không cần kết nối ngoài không?

---

## 5. Thực hành DIP

Mở package `com.knowledge.solid.d_dip` trong `SOLID/practice`:
1. **Ví dụ tham khảo**: So sánh `bad/BadOrderService.java` và nhóm class trong `good/`, chạy `DipExampleTest.java`.
2. **Bài tập tự làm**: Mở `exercise/CheckoutService.java` (cùng `VnPayPaymentGateway.java`, `FileAuditLogger.java`) và `CheckoutServiceTest.java`.
   * **Vấn đề**: `CheckoutService` tự `new VnPayPaymentGateway()` và `new FileAuditLogger()` bên trong, khiến bạn không thể đổi cổng thanh toán (ví dụ sang MoMo/Stripe) hay thay logger trong Unit Test.
   * **Nhiệm vụ**: Trích xuất interface `PaymentGateway` và `AuditLogger`, tiêm vào `CheckoutService` qua constructor (Constructor Injection), và chứng minh bằng test rằng bạn có thể dễ dàng thay bằng implementation mới hoặc fake/stub.
   * **Điều kiện hoàn thành**: Chạy `mvn test -Dtest=CheckoutServiceTest` pass 100%.
