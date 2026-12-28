# 09. Observer Pattern

- **Nhóm:** Behavioral (Hành vi)
- **Mục đích:** Định nghĩa mối quan hệ **1 – nhiều (one-to-many)** giữa các đối tượng: khi một đối tượng (**Subject / Publisher**) thay đổi trạng thái, tất cả các đối tượng đang đăng ký theo dõi (**Observer / Listener**) sẽ tự động được thông báo và cập nhật.

---

## 1. Vấn đề đặt ra

Khi một đơn hàng chuyển trạng thái (ví dụ `CREATED → PAID → SHIPPED → DELIVERED`), nhiều module khác nhau cần phản ứng:
- Gửi email cho khách hàng (`EmailAlertListener`)
- Cập nhật trạng thái kho (`InventorySyncListener`)
- Ghi log kiểm toán / thống kê (`AuditLogListener`)

Nếu `OrderService` gọi cứng trực tiếp cả 3 module trên, mỗi lần thêm một hành động mới (ví dụ cộng điểm thưởng VIP hay đẩy thông báo Slack), bạn lại phải sửa `OrderService`.

---

## 2. Giải pháp của Observer

- `OrderEventPublisher` (**Subject**) quản lý danh sách các `OrderEventListener` (**Observer**) thông qua `subscribe(...)` và `unsubscribe(...)`.
- Khi trạng thái đơn hàng thay đổi, Publisher chỉ cần phát sự kiện `publish(OrderEvent)` — không cần biết có bao nhiêu listener hay từng listener làm gì bên trong.
- Dùng `CopyOnWriteArrayList` giúp an toàn khi một listener tự hủy đăng ký trong lúc duyệt danh sách, đồng thời an toàn đa luồng.

```mermaid
classDiagram
    class OrderEventPublisher {
        -List~OrderEventListener~ listeners
        +subscribe(listener) void
        +unsubscribe(listener) void
        +updateOrderStatus(orderId, status) void
    }
    class OrderEventListener {
        <<interface>>
        +onOrderEvent(event) void
    }
    class EmailAlertListener
    class InventorySyncListener
    class AuditLogListener

    OrderEventPublisher o--> OrderEventListener : notifies
    OrderEventListener <|.. EmailAlertListener
    OrderEventListener <|.. InventorySyncListener
    OrderEventListener <|.. AuditLogListener
```

---

## 3. Lưu ý thực tế khi dùng Observer

1. **Memory Leak (Lapsed Listener Problem):** Nếu một observer ngắn hạn đăng ký vào một publisher sống lâu nhưng quên gọi `unsubscribe()`, Garbage Collector không thể thu hồi observer đó.
2. **Thứ tự & Ngoại lệ:** Không nên phụ thuộc vào thứ tự chạy giữa các observer; cân nhắc xử lý exception của từng listener để một listener lỗi không chặn các listener còn lại.
3. **Observer vs Pub/Sub (Kafka/RabbitMQ):** Observer diễn ra đồng bộ (thường trong cùng 1 tiến trình JVM, Subject giữ trực tiếp danh sách Observer), còn Pub/Sub thường qua một Message Broker trung gian và bất đồng bộ giữa nhiều service.

---

## 4. Ví dụ thực tế trong Java / Spring

- **Spring Events:** `ApplicationEventPublisher#publishEvent(...)` + `@EventListener` / `@TransactionalEventListener`.
- **Java UI:** Swing `ActionListener`, JavaFX `ChangeListener`.
- **Reactive Java:** `java.util.concurrent.Flow` (Publisher / Subscriber), Project Reactor, RxJava.
- *(Lưu ý: `java.util.Observable` cũ của JDK đã bị **deprecated từ Java 9** vì thiết kế cứng nhắc — nên tự định nghĩa interface gọn nhẹ như ví dụ này hoặc dùng Spring Events.)*

---

## 5. Cấu trúc code trong thư mục này

- `OrderStatus.java`, `OrderEvent.java`: Mô hình sự kiện đơn hàng (`enum` + `record`).
- `OrderEventListener.java`: Observer interface.
- `OrderEventPublisher.java`: Subject quản lý đăng ký và phát sự kiện.
- `EmailAlertListener.java`, `InventorySyncListener.java`, `AuditLogListener.java`: 3 Concrete Observer phản ứng khác nhau với cùng một sự kiện.
- `Main.java` & `ObserverTest.java`: Demo và Unit Test cho `subscribe`, `unsubscribe` và lọc sự kiện theo từng listener.
