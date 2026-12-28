# 07. Proxy Pattern

- **Nhóm:** Structural (Cấu trúc)
- **Mục đích:** Cung cấp một đối tượng **đại diện (surrogate/placeholder)** đứng trước đối tượng thật để **kiểm soát quyền truy cập** tới nó (như phân quyền, caching, lazy loading, logging, rate limiting).

---

## 1. Vấn đề đặt ra

Giả sử bạn có `DatabaseReportService` thực hiện truy vấn báo cáo doanh thu rất nặng. Bạn muốn:
1. Chỉ cho phép người dùng có vai trò `ADMIN` hoặc `ANALYST` xem báo cáo (từ chối `GUEST`).
2. **Cache** kết quả báo cáo để lần gọi tiếp theo không phải query lại database tốn tài nguyên.

Nếu nhét hết logic kiểm tra quyền và caching vào thẳng `DatabaseReportService`, class này sẽ phình to, vi phạm **SRP** và khó tái sử dụng.

---

## 2. Giải pháp của Proxy

Tạo `ReportServiceProxy` cài đặt **cùng interface `ReportService`** với đối tượng thật:
- Client gọi `reportService.fetchReport(user, reportId)` như bình thường, không cần biết đang làm việc với Proxy hay RealSubject.
- Proxy chặn trước lời gọi: kiểm tra phân quyền → kiểm tra cache → chỉ khi cache miss mới gọi `DatabaseReportService` (RealSubject) rồi lưu cache.

```mermaid
classDiagram
    class ReportService {
        <<interface>>
        +fetchReport(user, reportId) String
    }
    class DatabaseReportService {
        -int queryCount
        +fetchReport(user, reportId) String
        +getQueryCount() int
    }
    class ReportServiceProxy {
        -DatabaseReportService realService
        -Map~String,String~ cache
        +fetchReport(user, reportId) String
        +clearCache() void
    }

    ReportService <|.. DatabaseReportService
    ReportService <|.. ReportServiceProxy
    ReportServiceProxy --> DatabaseReportService : controls access
```

---

## 3. Các loại Proxy phổ biến

1. **Protection Proxy:** Kiểm tra quyền truy cập (authorization) trước khi cho gọi đối tượng thật.
2. **Caching Proxy:** Lưu tạm kết quả của các tác vụ nặng để trả về ngay khi gặp lại cùng tham số.
3. **Virtual Proxy (Lazy Loading):** Trì hoãn việc khởi tạo object nặng cho đến khi thật sự có yêu cầu dùng tới.
4. **Remote Proxy:** Đại diện cục bộ cho một dịch vụ chạy trên máy chủ khác (RPC, gRPC stub, Feign Client).

---

## 4. Ví dụ thực tế cực kỳ phổ biến trong hệ sinh thái Java

Nếu bạn dùng **Spring Boot** hay **Hibernate**, bạn đang dùng Proxy **mỗi ngày**:
- **Spring AOP (`@Transactional`, `@Cacheable`, `@Async`, `@PreAuthorize`)**: Spring tạo ra JDK Dynamic Proxy (`java.lang.reflect.Proxy`) hoặc CGLIB Proxy bọc quanh Bean của bạn để mở transaction / check cache / check quyền tự động.
- **Hibernate / JPA Lazy Loading**: Khi khai báo `@OneToMany(fetch = FetchType.LAZY)`, Hibernate tạo ra proxy đại diện cho entity/collection và chỉ chạy SQL khi bạn thực sự truy cập nó.

---

## 5. Cấu trúc code trong thư mục này

- `UserRole.java`, `UserContext.java`: Thông tin người dùng và phân quyền (`ADMIN`, `ANALYST`, `GUEST`).
- `ReportService.java`: Subject interface.
- `DatabaseReportService.java`: RealSubject giả lập truy vấn nặng (có đếm `queryCount` để kiểm chứng cache hit/miss).
- `ReportServiceProxy.java`: Kết hợp **Protection Proxy** + **Caching Proxy**.
- `Main.java` & `ProxyTest.java`: Demo và Unit Test chứng minh chặn quyền `GUEST`, cache hit không tăng `queryCount`, và làm mới sau `clearCache()`.
