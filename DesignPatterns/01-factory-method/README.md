# 01. Factory Method Pattern

- **Nhóm:** Creational (Khởi tạo)
- **Mục đích:** Định nghĩa một phương thức (interface/abstract method) để tạo đối tượng, nhưng để **lớp con quyết định class cụ thể nào sẽ được khởi tạo**.

---

## 1. Vấn đề đặt ra

Giả sử bạn có một luồng xử lý gửi cảnh báo (`NotificationSender`) gồm nhiều bước chung: validate dữ liệu, định dạng nội dung, gửi thông báo và ghi log kết quả.

Nếu code nghiệp vụ gọi trực tiếp `new EmailNotification()` bên trong:
- Khi cần hỗ trợ thêm **SMS**, **Push Notification**, **Zalo**, bạn phải sửa code cũ bằng nhiều nhánh `if-else` / `switch`.
- Logic nghiệp vụ bị gắn chặt (*tight coupling*) với từng class cụ thể, vi phạm **Open/Closed Principle (OCP)**.

---

## 2. Giải pháp của Factory Method

Tách bước khởi tạo đối tượng ra thành một phương thức riêng gọi là **Factory Method** (`createNotification()`):
1. Lớp cha `NotificationSender` (**Creator**) chứa luồng xử lý chung (`sendAlert(...)`) và chỉ làm việc với interface `Notification` (**Product**).
2. Mỗi lớp con (**Concrete Creator**) như `EmailNotificationSender`, `SmsNotificationSender`, `PushNotificationSender` sẽ override `createNotification()` để trả về loại thông báo tương ứng.

```mermaid
classDiagram
    class Notification {
        <<interface>>
        +channel() String
        +send(recipient, message) String
    }
    class EmailNotification
    class SmsNotification
    class PushNotification

    class NotificationSender {
        <<abstract>>
        +sendAlert(recipient, message) String
        #createNotification() Notification
    }
    class EmailNotificationSender {
        #createNotification() Notification
    }
    class SmsNotificationSender {
        #createNotification() Notification
    }
    class PushNotificationSender {
        #createNotification() Notification
    }

    Notification <|.. EmailNotification
    Notification <|.. SmsNotification
    Notification <|.. PushNotification
    NotificationSender <|-- EmailNotificationSender
    NotificationSender <|-- SmsNotificationSender
    NotificationSender <|-- PushNotificationSender
    NotificationSender ..> Notification : creates & uses
```

---

## 3. Phân biệt nhanh: Simple Factory vs Factory Method

- **Simple Factory** *(idiom phổ biến, không phải GoF pattern)*: Một class duy nhất có hàm `create(String type)` dùng `switch-case`. Nhanh gọn cho trường hợp nhỏ nhưng vẫn phải sửa `switch` khi thêm loại mới.
- **Factory Method**: Dùng kế thừa/đa hình. Khi thêm kênh `SlackNotification`, bạn chỉ cần tạo thêm `SlackNotification` + `SlackNotificationSender` mà **không sửa code cũ**.

---

## 4. Khi nào nên dùng & khi nào nên tránh

### Nên dùng khi:
- Không biết trước chính xác kiểu đối tượng cụ thể cần tạo cho tới lúc chạy, hoặc muốn mở rộng nhiều biến thể về sau.
- Muốn tách logic khởi tạo phức tạp khỏi luồng nghiệp vụ chung.
- Xây dựng framework / thư viện để người dùng tự mở rộng sản phẩm của riêng họ.

### Tránh lạm dụng khi:
- Ứng dụng chỉ có 1–2 class cố định, không có nhu cầu mở rộng → dùng trực tiếp `new` cho đơn giản.
- Quá nhiều subclass creator nhỏ lẻ không chứa thêm hành vi gì khác → cân nhắc dùng `Map<Channel, Supplier<Notification>>` trong Java 8+.

---

## 5. Ưu điểm & Nhược điểm

| Ưu điểm | Nhược điểm |
|---------|------------|
| Giảm phụ thuộc giữa Creator và Concrete Product | Tăng số lượng class (mỗi loại product mới thường đi kèm 1 creator mới) |
| Tuân thủ **SRP** (tách riêng nơi tạo object) & **OCP** (dễ mở rộng) | Code hơi phân mảnh nếu hệ thống quá đơn giản |
| Dễ mock/stub trong Unit Test | |

---

## 6. Ví dụ thực tế trong Java / Spring

- `java.util.Collection#iterator()` — mỗi collection (`ArrayList`, `HashSet`, `LinkedList`) tự quyết định trả về `Iterator` cụ thể nào.
- `java.net.URLStreamHandlerFactory#createURLStreamHandler(String)`
- `java.text.NumberFormat#getInstance()` / `java.util.Calendar#getInstance()`
- Spring: `FactoryBean<T>#getObject()`

---

## 7. Cấu trúc code trong thư mục này

- `Notification.java`: Product interface.
- `EmailNotification.java`, `SmsNotification.java`, `PushNotification.java`: Concrete Products.
- `NotificationSender.java`: Abstract Creator chứa workflow `sendAlert(...)` và factory method `createNotification()`.
- `EmailNotificationSender.java`, `SmsNotificationSender.java`, `PushNotificationSender.java`: Concrete Creators.
- `Main.java`: Chương trình demo chạy console.
- `FactoryMethodTest.java`: JUnit 5 kiểm chứng gửi từng kênh và khả năng mở rộng kênh mới mà không sửa code cũ.
