# Top 10 Design Patterns với Java 17

Tổng hợp lý thuyết trọng tâm, sơ đồ cấu trúc, ví dụ thực tế chạy được bằng **Java 17** và bộ **Unit Test (JUnit 5)** cho 10 Design Pattern phổ biến nhất trong phát triển phần mềm.

Mỗi pattern được tách thành **một thư mục độc lập** (vừa có file `README.md` lý thuyết, vừa là một Maven module chứa source code `Main.java` và Unit Test).

---

## Danh mục 10 Design Patterns

### 1. Nhóm Khởi tạo (Creational) — *Cách tạo đối tượng linh hoạt*

| # | Pattern | Thư mục | Bài toán ví dụ |
|---|---------|---------|----------------|
| 01 | **Factory Method** | [01-factory-method](./01-factory-method/README.md) | Hệ thống gửi thông báo đa kênh (Email, SMS, Push) |
| 02 | **Builder** | [02-builder](./02-builder/README.md) | Xây dựng `HttpRequest` immutable nhiều tham số tùy chọn |
| 03 | **Singleton** | [03-singleton](./03-singleton/README.md) | Quản lý cấu hình ứng dụng (Bill Pugh Holder & Enum) |

### 2. Nhóm Cấu trúc (Structural) — *Cách kết nối & mở rộng cấu trúc*

| # | Pattern | Thư mục | Bài toán ví dụ |
|---|---------|---------|----------------|
| 04 | **Adapter** | [04-adapter](./04-adapter/README.md) | Tích hợp SDK thanh toán cũ (`LegacyStripeSdk`) vào hệ thống mới |
| 05 | **Decorator** | [05-decorator](./05-decorator/README.md) | Bọc thêm Nén (GZIP), Mã hóa và Logging cho `DataSource` |
| 06 | **Facade** | [06-facade](./06-facade/README.md) | Quy trình đặt hàng tổng hợp Kho, Thanh toán, Vận chuyển, Thông báo |
| 07 | **Proxy** | [07-proxy](./07-proxy/README.md) | Bảo vệ phân quyền & Caching kết quả truy vấn báo cáo |

### 3. Nhóm Hành vi (Behavioral) — *Cách phân chia trách nhiệm & giao tiếp*

| # | Pattern | Thư mục | Bài toán ví dụ |
|---|---------|---------|----------------|
| 08 | **Strategy** | [08-strategy](./08-strategy/README.md) | Tính phí vận chuyển đa chiến lược & kết hợp Java Lambda |
| 09 | **Observer** | [09-observer](./09-observer/README.md) | Hệ thống lắng nghe sự kiện thay đổi trạng thái đơn hàng |
| 10 | **Chain of Responsibility** | [10-chain-of-responsibility](./10-chain-of-responsibility/README.md) | Chuỗi HTTP Middleware (Auth → Role → Rate Limit → Validation) |

---

## Gợi ý lộ trình học

1. **Dễ áp dụng ngay**: `08-strategy` → `01-factory-method` → `02-builder` → `06-facade`
2. **Nâng cấp thiết kế**: `04-adapter` → `05-decorator` → `09-observer` → `10-chain-of-responsibility`
3. **Kiểm soát & kiến trúc thực chiến**: `07-proxy` → `03-singleton`

---

## Cách mở và chạy

### Trong IntelliJ IDEA
1. Chuột phải vào `DesignPatterns/pom.xml` → chọn **Add as Maven Project** (toàn bộ 10 module con sẽ tự động được nhận diện).
2. Đảm bảo Project SDK là **JDK 17** trở lên.
3. Mở file `Main.java` trong từng thư mục pattern để chạy demo console, hoặc chạy `*Test.java` bằng JUnit 5.

### Bằng Terminal (PowerShell / CMD)
Tại thư mục `DesignPatterns/`:

```powershell
# Nếu terminal mặc định đang trỏ sang JDK khác, đặt JAVA_HOME sang JDK 17:
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'

# Biên dịch và chạy toàn bộ Unit Test của cả 10 pattern
mvn test

# Chỉ chạy test cho một pattern cụ thể (ví dụ 01-factory-method)
mvn test -pl 01-factory-method
```
