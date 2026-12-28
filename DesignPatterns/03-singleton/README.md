# 03. Singleton Pattern

- **Nhóm:** Creational (Khởi tạo)
- **Mục đích:** Đảm bảo một class **chỉ có duy nhất một instance** trong suốt vòng đời ứng dụng và cung cấp một điểm truy cập toàn cục (`getInstance()`) tới instance đó.

---

## 1. Các cách cài đặt Singleton chuẩn trong Java

Trong môi trường đa luồng (multi-threading), cài đặt `if (instance == null) instance = new ...` đơn giản là **sai** vì 2 thread có thể tạo ra 2 instance cùng lúc.

Dưới đây là 4 cách phổ biến trong Java:

| Cách cài đặt | Lazy Loading | Thread-safe | Ghi chú |
|--------------|--------------|-------------|---------|
| **1. Eager Initialization** (`private static final INSTANCE = new ...`) | Không | Có | Đơn giản, phù hợp nếu object nhẹ và luôn dùng |
| **2. Double-Checked Locking** (`volatile` + `synchronized`) | Có | Có | Dễ viết sai nếu quên `volatile` |
| **3. Bill Pugh (Static Inner Holder)** | Có | Có | **Khuyên dùng** — gọn, lazy, tận dụng cơ chế class loading của JVM |
| **4. Enum Singleton** (`enum X { INSTANCE; }`) | Khi enum load | Có | **An toàn nhất** (Joshua Bloch - *Effective Java*), chống cả Reflection và Serialization |

```mermaid
classDiagram
    class AppConfigManager {
        -Map~String,String~ properties
        -AppConfigManager()
        +getInstance() AppConfigManager
        +get(key) String
        +set(key, value) void
    }
    class Holder {
        <<static inner>>
        -static final AppConfigManager INSTANCE
    }
    AppConfigManager +-- Holder
```

---

## 2. Cảnh báo quan trọng: Tại sao không nên lạm dụng Singleton?

Singleton thường bị xem là **anti-pattern** khi dùng bừa bãi vì:
1. **Ẩn giấu phụ thuộc (Hidden Dependencies):** Các class gọi trực tiếp `AppConfigManager.getInstance()` bên trong khiến chữ ký constructor không thể hiện rõ nó cần gì.
2. **Khó viết Unit Test:** Trạng thái toàn cục (global mutable state) làm test này ảnh hưởng tới test kia và rất khó mock.
3. **Vi phạm SRP:** Class vừa làm nhiệm vụ nghiệp vụ, vừa tự quản lý vòng đời khởi tạo của chính nó.

> **Thực tế trong Java hiện đại (Spring Boot / CDI / Guice):** Thay vì tự viết `Singleton` thủ công, bạn viết class bình thường (POJO), nhận dependency qua constructor, và để **Dependency Injection Container** (ví dụ `@Service`, `@Component` mặc định scope là `singleton` trong Spring) quản lý duy nhất 1 instance.

---

## 3. Khi nào nên dùng?

- Hệ thống không dùng DI container và thực sự cần đúng 1 điểm quản lý tài nguyên dùng chung (logger, config registry, hardware/driver pool).
- Đọc hiểu codebase cũ và các thư viện chuẩn của Java.

---

## 4. Ví dụ thực tế trong Java

- `java.lang.Runtime#getRuntime()`
- `java.awt.Desktop#getDesktop()`
- `java.util.logging.LogManager#getLogManager()`
- Spring Beans với default scope `ConfigurableBeanFactory.SCOPE_SINGLETON`

---

## 5. Cấu trúc code trong thư mục này

- `AppConfigManager.java`: Cài đặt chuẩn theo **Bill Pugh Holder** (thread-safe, lazy, dùng `ConcurrentHashMap`).
- `EnumConfigRegistry.java`: Cài đặt theo **Enum Singleton** (chống reflection & serialization).
- `Main.java`: Demo truy cập cấu hình dùng chung từ nhiều nơi.
- `SingletonTest.java`: Kiểm chứng tính duy nhất cả trên đơn luồng lẫn **đa luồng (multi-thread)** với `ExecutorService` + `CountDownLatch`.
