# 04. Adapter Pattern

- **Nhóm:** Structural (Cấu trúc)
- **Mục đích:** Chuyển đổi interface của một class có sẵn thành một interface khác mà client mong muốn, giúp **các thành phần không tương thích làm việc được với nhau** mà không cần sửa code gốc.

---

## 1. Vấn đề đặt ra

Hệ thống thanh toán nội bộ của bạn chuẩn hóa theo interface `PaymentGateway`:
```java
PaymentResult pay(String orderId, BigDecimal amountUsd);
```
Bạn cần tích hợp một thư viện bên thứ 3 là `LegacyStripeSdk` (không thể sửa mã nguồn SDK). Tuy nhiên, SDK này có chữ ký hoàn toàn khác:
- Tên method là `makeCharge(long amountInCents, String currency, String reference)`
- Nhận đơn vị **cents** (`long`) thay vì USD (`BigDecimal`)
- Trả về chuỗi mã giao dịch thô (`"ch_..."`) thay vì `PaymentResult`

Nếu gọi trực tiếp `LegacyStripeSdk` khắp nơi trong code nghiệp vụ, hệ thống sẽ bị khóa chặt vào SDK đó.

---

## 2. Giải pháp của Adapter

Tạo lớp `StripePaymentAdapter` cài đặt `PaymentGateway` và giữ (compose) một tham chiếu tới `LegacyStripeSdk` (**Object Adapter**):
- Nhận lời gọi theo chuẩn mới `pay(orderId, amountUsd)`.
- Quy đổi `BigDecimal` USD → `long` cents, gọi `legacyStripeSdk.makeCharge(...)`.
- Đóng gói kết quả trả về thành `PaymentResult`.

```mermaid
classDiagram
    class CheckoutService {
        -PaymentGateway gateway
        +checkout(orderId, amountUsd) PaymentResult
    }
    class PaymentGateway {
        <<interface>>
        +pay(orderId, amountUsd) PaymentResult
    }
    class StripePaymentAdapter {
        -LegacyStripeSdk stripeSdk
        +pay(orderId, amountUsd) PaymentResult
    }
    class LegacyStripeSdk {
        +makeCharge(amountInCents, currency, reference) String
    }

    CheckoutService --> PaymentGateway
    PaymentGateway <|.. StripePaymentAdapter
    StripePaymentAdapter --> LegacyStripeSdk : delegates & translates
```

---

## 3. Object Adapter vs Class Adapter

- **Object Adapter (Khuyên dùng trong Java):** Dùng **composition** (giữ field `LegacyStripeSdk` bên trong Adapter). Linh hoạt, adapter có thể làm việc với mọi lớp con của Adaptee và không bị giới hạn đơn kế thừa trong Java.
- **Class Adapter:** Dùng kế thừa (`extends Adaptee implements Target`). Ít dùng trong Java vì Java không hỗ trợ đa kế thừa class.

---

## 4. Khi nào nên dùng & khi nào nên tránh

### Nên dùng khi:
- Tích hợp **SDK/API bên thứ 3** hoặc thư viện legacy mà bạn không thể (hoặc không nên) sửa mã nguồn.
- Muốn cô lập phần nghiệp vụ lõi (Domain) khỏi chi tiết thay đổi của nhà cung cấp ngoài (*Anti-Corruption Layer*).

### Tránh lạm dụng khi:
- Cả hai phía đều là code nội bộ do bạn kiểm soát hoàn toàn và có thể refactor trực tiếp cho đồng bộ.

---

## 5. Ví dụ thực tế trong Java / Spring

- `java.io.InputStreamReader(InputStream)` — chuyển đổi byte stream (`InputStream`) thành character stream (`Reader`).
- `java.io.OutputStreamWriter(OutputStream)`
- `java.util.Arrays#asList(T...)` — bọc mảng thành `List`.
- Spring MVC: `HandlerAdapter` giúp `DispatcherServlet` gọi được nhiều loại Controller khác nhau.

---

## 6. Cấu trúc code trong thư mục này

- `PaymentResult.java`: `record` chuẩn hóa kết quả giao dịch.
- `PaymentGateway.java`: Target interface mà hệ thống nội bộ sử dụng.
- `LegacyStripeSdk.java`: Adaptee (giả lập SDK cũ không tương thích).
- `StripePaymentAdapter.java`: Object Adapter chuyển đổi giữa `PaymentGateway` và `LegacyStripeSdk`.
- `CheckoutService.java`: Client chỉ phụ thuộc vào `PaymentGateway`.
- `Main.java` & `AdapterTest.java`: Demo và Unit Test kiểm chứng quy đổi USD ↔ cents và xử lý lỗi từ SDK.
