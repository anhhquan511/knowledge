# 02. Builder Pattern

- **Nhóm:** Creational (Khởi tạo)
- **Mục đích:** Tách việc xây dựng một đối tượng phức tạp ra khỏi biểu diễn của nó, giúp tạo object từng bước rõ ràng và đảm bảo tính **bất biến (immutable)**.

---

## 1. Vấn đề đặt ra

Khi một class có nhiều thuộc tính tùy chọn (ví dụ `HttpRequest` có `method`, `url`, `headers`, `queryParams`, `body`, `timeoutSeconds`, `followRedirects`, `retryCount`...):

1. **Telescoping Constructor (Constructor chồng chất):**
   ```java
   new HttpRequest("POST", "https://api.example.com", headers, null, body, 30, true, 3);
   ```
   Khó đọc, rất dễ truyền nhầm thứ tự các tham số cùng kiểu (`int`, `boolean`, `String`).
2. **JavaBeans (`setXxx()`):**
   Object có thể bị đặt ở trạng thái không hợp lệ (chỉ gọi nửa chừng các setter) và **không thể làm `immutable`** (khó đảm bảo thread-safety).

---

## 2. Giải pháp của Builder

Sử dụng một lớp `Builder` (trong Java rất phổ biến là **static nested class** theo *Effective Java — Item 2*):
- Các trường **bắt buộc** truyền ngay vào constructor của `Builder` (hoặc hàm factory tĩnh `HttpRequest.builder(method, url)`).
- Các trường **tùy chọn** được gán qua các method fluent trả về `this` (ví dụ `.header(...)`, `.timeoutSeconds(...)`).
- Hàm `.build()` kiểm tra hợp lệ toàn bộ dữ liệu rồi trả về đối tượng **immutable** (`final` fields + defensive copy cho Collection/Map).

```mermaid
classDiagram
    class HttpRequest {
        -HttpMethod method
        -String url
        -Map~String,String~ headers
        -Map~String,String~ queryParams
        -String body
        -int timeoutSeconds
        -boolean followRedirects
        +builder(method, url) Builder
        +fullUrl() String
    }
    class Builder {
        -HttpMethod method
        -String url
        +header(key, value) Builder
        +queryParam(key, value) Builder
        +body(body) Builder
        +timeoutSeconds(seconds) Builder
        +followRedirects(enabled) Builder
        +build() HttpRequest
    }
    class HttpRequestDirector {
        +jsonPost(url, jsonBody) HttpRequest
        +authorizedGet(url, bearerToken) HttpRequest
    }

    HttpRequest *-- Builder
    HttpRequestDirector ..> Builder : orchestrates presets
```

---

## 3. Khi nào nên dùng & khi nào nên tránh

### Nên dùng khi:
- Class có từ **4 tham số trở lên**, đặc biệt khi nhiều tham số là tùy chọn hoặc có cùng kiểu dữ liệu.
- Muốn tạo đối tượng **immutable** nhưng vẫn có cú pháp khởi tạo dễ đọc.
- Cần validate ràng buộc giữa nhiều thuộc tính trước khi đối tượng được sinh ra (ví dụ `GET` không nên có `body`, `timeoutSeconds` phải > 0).

### Tránh lạm dụng khi:
- Class chỉ có 1–3 trường đơn giản → dùng constructor thông thường hoặc Java `record` là đủ.

---

## 4. Ưu điểm & Nhược điểm

| Ưu điểm | Nhược điểm |
|---------|------------|
| Code khởi tạo dễ đọc như văn xuôi (Fluent API) | Viết thêm code boilerplate (có thể giảm bằng Lombok `@Builder` hoặc IDE generator) |
| Đảm bảo đối tượng tạo ra luôn hợp lệ và immutable | Tốn thêm 1 object `Builder` tạm thời lúc khởi tạo |
| Hỗ trợ tốt việc tạo các cấu hình mẫu qua `Director` | |

---

## 5. Ví dụ thực tế trong Java / Spring

- `java.net.http.HttpRequest.newBuilder()` (Java 11+)
- `java.lang.StringBuilder` / `StringBuffer`
- `java.util.stream.Stream.builder()`
- Spring: `UriComponentsBuilder`, `ResponseEntity.ok().header(...).body(...)`, `WebClient.builder()`
- Lombok: `@Builder`

---

## 6. Cấu trúc code trong thư mục này

- `HttpMethod.java`: Enum các phương thức HTTP (`GET`, `POST`, `PUT`, `DELETE`).
- `HttpRequest.java`: Đối tượng immutable cùng `HttpRequest.Builder` và validation tại `build()`.
- `HttpRequestDirector.java`: Lớp tạo nhanh các preset request thường dùng (JSON POST, Authorized GET).
- `Main.java`: Demo dựng nhiều loại request khác nhau.
- `BuilderTest.java`: Kiểm chứng giá trị mặc định, immutability, ghép query string và validation lỗi.
