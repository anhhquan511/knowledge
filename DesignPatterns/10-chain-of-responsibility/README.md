# 10. Chain of Responsibility Pattern

- **Nhóm:** Behavioral (Hành vi)
- **Mục đích:** Truyền một yêu cầu đi qua **một chuỗi các bộ xử lý (handlers)**. Mỗi bộ xử lý quyết định hoặc **tự xử lý / dừng chuỗi sớm (short-circuit)**, hoặc **chuyển tiếp** yêu cầu sang bộ xử lý kế tiếp trong chuỗi.

---

## 1. Vấn đề đặt ra

Trước khi một API Request chạm tới controller nghiệp vụ, hệ thống cần đi qua nhiều bước kiểm tra theo thứ tự:
1. **Authentication:** API key có hợp lệ không? (401 Unauthorized)
2. **Authorization:** Người dùng có đủ quyền truy cập endpoint này không? (403 Forbidden)
3. **Rate Limiting:** IP này có gửi quá nhiều request không? (429 Too Many Requests)
4. **Validation:** Dữ liệu payload có hợp lệ không? (400 Bad Request)

Nếu viết dồn toàn bộ vào một hàm khổng lồ với hàng loạt khối `if (...) return ...;`, bạn sẽ rất khó tái sử dụng từng bước cho các endpoint khác nhau, khó đổi thứ tự kiểm tra hoặc bật/tắt một bước.

---

## 2. Giải pháp của Chain of Responsibility

- Mỗi bước kiểm tra trở thành một lớp con kế thừa `RequestMiddleware` (chỉ làm **đúng 1 trách nhiệm — SRP**).
- Các handler được nối với nhau thành chuỗi tuyến tính:
  ```java
  RequestMiddleware chain = RequestMiddleware.link(
      new AuthenticationMiddleware(validKeys),
      new AuthorizationMiddleware("ADMIN"),
      new RateLimitMiddleware(3),
      new PayloadValidationMiddleware(),
      new BusinessHandlerMiddleware()
  );
  ```
- Bất kỳ handler nào phát hiện vi phạm đều có thể trả về lỗi ngay lập tức (`401`, `403`, `429`, `400`) mà không gọi bước tiếp theo.

```mermaid
flowchart LR
    Req["ApiRequest"] --> Auth["AuthenticationMiddleware (401)"]
    Auth --> Role["AuthorizationMiddleware (403)"]
    Role --> Rate["RateLimitMiddleware (429)"]
    Rate --> Valid["PayloadValidationMiddleware (400)"]
    Valid --> Biz["BusinessHandlerMiddleware (200)"]
```

---

## 3. Khi nào nên dùng & lưu ý

### Nên dùng khi:
- Cần chạy nhiều bước kiểm tra / tiền xử lý độc lập theo một thứ tự có thể cấu hình linh hoạt.
- Tập hợp các handler và thứ tự của chúng có thể thay đổi tùy theo route, loại request hoặc cấu hình runtime.

### Lưu ý:
- Luôn đảm bảo có **điểm kết thúc rõ ràng** (hoặc fallback handler) để request không bị rơi vào im lặng.
- Cẩn thận không tạo chuỗi vòng lặp (`A → B → A`).

---

## 4. Ví dụ thực tế trong Java / Spring

- **Servlet Filter Chain:** `jakarta.servlet.Filter#doFilter(request, response, FilterChain)`
- **Spring Security:** `SecurityFilterChain` (chuỗi hàng chục filter xử lý CORS, CSRF, JWT, Authorization...)
- **Netty:** `ChannelPipeline` & `ChannelHandler`
- **Java Logging:** `java.util.logging.Logger#log(...)`

---

## 5. Cấu trúc code trong thư mục này

- `ApiRequest.java`, `ApiResponse.java`: `record` dữ liệu request/response.
- `RequestMiddleware.java`: Abstract Handler hỗ trợ nối chuỗi gọn gàng qua `RequestMiddleware.link(...)`.
- `AuthenticationMiddleware.java`: Kiểm tra API key (401).
- `AuthorizationMiddleware.java`: Kiểm tra role yêu cầu (403).
- `RateLimitMiddleware.java`: Giới hạn số lượt gọi theo IP (429).
- `PayloadValidationMiddleware.java`: Kiểm tra payload không rỗng (400).
- `BusinessHandlerMiddleware.java`: Handler cuối cùng xử lý nghiệp vụ (200).
- `Main.java` & `ChainOfResponsibilityTest.java`: Demo và Unit Test cho luồng 200 OK cùng tất cả các điểm dừng sớm (401, 403, 429, 400).
