# 05. Decorator Pattern

- **Nhóm:** Structural (Cấu trúc)
- **Mục đích:** Gắn thêm hành vi/trách nhiệm mới cho một đối tượng **một cách linh hoạt lúc chạy (runtime)** bằng cách bọc nó bên trong các lớp wrapper có cùng interface — thay vì tạo hàng loạt lớp con kế thừa.

---

## 1. Vấn đề đặt ra

Giả sử bạn có một `DataSource` để đọc/ghi dữ liệu. Bạn muốn thêm các tính năng tùy chọn:
- Mã hóa dữ liệu (Encryption)
- Nén dữ liệu (Compression)
- Ghi nhật ký (Logging)

Nếu dùng kế thừa thuần túy, bạn sẽ gặp **bùng nổ tổ hợp lớp con**: `EncryptedDataSource`, `CompressedDataSource`, `EncryptedAndCompressedDataSource`, `LoggedEncryptedAndCompressedDataSource`... Chỉ 3 tính năng đã sinh ra $2^3 - 1 = 7$ tổ hợp!

---

## 2. Giải pháp của Decorator

Dùng **Composition over Inheritance**:
- Tất cả thành phần (object gốc và các lớp bọc) đều triển khai chung interface `DataSource`.
- Lớp trừu tượng `DataSourceDecorator` giữ một biến `protected final DataSource wrappee` và ủy quyền lời gọi cho nó.
- Các Concrete Decorator (`CompressionDecorator`, `EncryptionDecorator`, `LoggingDecorator`) thêm logic **trước hoặc sau** khi gọi `super.writeData(...)` / `super.readData()`.
- Bạn có thể xếp chồng bao nhiêu lớp tùy ý lúc chạy:
  ```java
  DataSource source = new LoggingDecorator(
      new EncryptionDecorator(
          new CompressionDecorator(new InMemoryDataSource())
      )
  );
  ```

```mermaid
classDiagram
    class DataSource {
        <<interface>>
        +writeData(data) void
        +readData() String
    }
    class InMemoryDataSource {
        -String storage
        +writeData(data) void
        +readData() String
    }
    class DataSourceDecorator {
        <<abstract>>
        #DataSource wrappee
        +writeData(data) void
        +readData() String
    }
    class CompressionDecorator
    class EncryptionDecorator
    class LoggingDecorator

    DataSource <|.. InMemoryDataSource
    DataSource <|.. DataSourceDecorator
    DataSourceDecorator o--> DataSource : wraps
    DataSourceDecorator <|-- CompressionDecorator
    DataSourceDecorator <|-- EncryptionDecorator
    DataSourceDecorator <|-- LoggingDecorator
```

---

## 3. Phân biệt nhanh: Decorator vs Adapter vs Proxy

| Pattern | Interface thay đổi? | Mục đích chính |
|---------|---------------------|----------------|
| **Adapter** | Có (chuyển A → B) | Kết nối 2 thành phần không tương thích |
| **Decorator** | Không (giữ nguyên) | **Cộng thêm** tính năng có thể xếp chồng linh hoạt |
| **Proxy** | Không (giữ nguyên) | **Kiểm soát** truy cập (cache, bảo mật, lazy load) |

---

## 4. Khi nào nên dùng & khi nào nên tránh

### Nên dùng khi:
- Cần kết hợp linh hoạt nhiều hành vi bổ sung (logging, caching, retry, nén, mã hóa) mà không làm phình lớp gốc.
- Không thể mở rộng bằng kế thừa (ví dụ class gốc là `final` hoặc số tổ hợp quá lớn).

### Lưu ý:
- Thứ tự bọc các Decorator có thể ảnh hưởng kết quả (ví dụ: **nén trước rồi mã hóa** tốt hơn mã hóa trước rồi nén).
- Quá nhiều lớp bọc lồng nhau làm stack trace dài hơn khi debug.

---

## 5. Ví dụ thực tế trong Java

- **Java I/O Streams** (ví dụ kinh điển nhất):
  ```java
  new BufferedInputStream(new GZIPInputStream(new FileInputStream("data.gz")));
  ```
- `Collections.unmodifiableList(list)`, `Collections.synchronizedMap(map)`
- Spring: `HttpServletRequestWrapper`, `CachingRequestWrapper`

---

## 6. Cấu trúc code trong thư mục này

- `DataSource.java`: Component interface (`writeData`, `readData`).
- `InMemoryDataSource.java`: Concrete Component lưu chuỗi thô trong bộ nhớ.
- `DataSourceDecorator.java`: Base Decorator giữ `wrappee`.
- `CompressionDecorator.java`: Nén/giải nén dữ liệu thật bằng `GZIPOutputStream` / `GZIPInputStream` chuẩn JDK + Base64.
- `EncryptionDecorator.java`: Mã hóa/giải mã dữ liệu bằng XOR + Base64.
- `LoggingDecorator.java`: Ghi lại lịch sử các thao tác đọc/ghi.
- `Main.java` & `DecoratorTest.java`: Chứng minh xếp chồng nhiều lớp bọc và phục hồi nguyên vẹn dữ liệu ban đầu.
