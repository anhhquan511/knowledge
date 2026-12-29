# Level 3: Component Diagram (Sơ đồ Thành phần)

> **Mục tiêu**: **Zoom in** vào bên trong **một Container cụ thể** (thường là một Backend Service hoặc ứng dụng phức tạp) để xem các **Component (thành phần/module)** cấu tạo nên nó, trách nhiệm của từng Component và cách chúng tương tác với nhau cũng như với các Container/Hệ thống bên ngoài.

---

## 1. "Component" trong C4 Model là gì?

Trong C4 Model, **Component** là một **nhóm các chức năng liên quan được đóng gói đằng sau một interface/ranh giới rõ ràng**, và **KHÔNG chạy độc lập** — tất cả các Component trong cùng một sơ đồ Level 3 đều chạy chung trong **cùng một tiến trình (in-process)** của Container cha.

### Ánh xạ Component sang ngôn ngữ lập trình thực tế:
- **Java / Spring Boot**: Một nhóm class thuộc cùng một vai trò/module (ví dụ: `OrderController`, `OrderService`, `PaymentGatewayClient`, `OrderRepository`, hoặc một Spring Modulith module).
- **C# / .NET**: Một tập class/service trong cùng assembly hoặc namespace chức năng.
- **Node.js / TypeScript (NestJS)**: Các Controller, Service, Provider, Repository trong một Module.
- **Go**: Một package có trách nhiệm rõ ràng (ví dụ: `pkg/order`, `pkg/pricing`, `pkg/paymentclient`).

> **Điểm phân biệt cốt lõi**:
> - **Container** gọi **Container** → qua mạng / IPC (HTTP, gRPC, TCP, Queue).
> - **Component** gọi **Component** (trong cùng Container) → gọi hàm trực tiếp trong bộ nhớ (*in-process method call / dependency injection*).

---

## 2. Khi nào NÊN và KHÔNG NÊN vẽ Level 3?

Simon Brown nhấn mạnh rằng **Level 3 là tùy chọn (Optional)** — bạn không cần vẽ Component Diagram cho mọi Container!

- **NÊN vẽ cho**:
  - Core Backend API / Monolith chứa logic nghiệp vụ phức tạp.
  - Các microservice trọng yếu có nhiều luồng tích hợp (Order, Payment, Billing, Auth).
  - Các ứng dụng mới đang trong giai đoạn thiết kế cấu trúc module (*Clean Architecture / Hexagonal / Layered*).
- **KHÔNG CẦN vẽ cho**:
  - Database (`PostgreSQL`), Cache (`Redis`), Message Broker (`Kafka`).
  - Các microservice CRUD siêu nhỏ chỉ có 1 Controller + 1 Service + 1 Repository.
  - SPA đơn giản nếu cấu trúc thư mục code đã tự nói lên tất cả.

---

## 3. Ví dụ minh họa (Zoom in vào `Order & Menu Service`)

Dưới đây là sơ đồ Level 3 khi zoom vào Container `Order & Menu Service` (Java 17 / Spring Boot) từ Level 2 của hệ thống **FoodFast**:

```mermaid
C4Component
    title Component Diagram — Order & Menu Service (Spring Boot)

    Container(apiGateway, "API Gateway", "Kong / NGINX", "Chuyển tiếp HTTP request.")
    ContainerDb(postgres, "Primary Database", "PostgreSQL 16", "Lưu dữ liệu đơn hàng & thực đơn.")
    ContainerDb(redis, "Cache Store", "Redis", "Cache thực đơn nhà hàng.")
    ContainerQueue(kafka, "Event Bus", "Apache Kafka", "Kênh sự kiện bất đồng bộ.")
    System_Ext(payment, "Cổng thanh toán", "VNPay / Momo")

    Container_Boundary(orderService, "Order & Menu Service (Spring Boot)") {
        Component(orderCtrl, "Order Controller", "Spring MVC REST Controller", "Tiếp nhận API đặt hàng, hủy đơn, tra cứu trạng thái và validate input.")
        Component(menuCtrl, "Menu Controller", "Spring MVC REST Controller", "Cung cấp API xem và cập nhật thực đơn nhà hàng.")
        Component(webhookCtrl, "Payment Webhook Controller", "Spring MVC REST Controller", "Nhận callback kết quả thanh toán từ cổng thanh toán.")

        Component(orderDomain, "Order Management Component", "Spring Service", "Xử lý quy trình đặt hàng, tính tổng tiền, kiểm tra voucher và chuyển trạng thái đơn.")
        Component(menuComponent, "Menu Catalog Component", "Spring Service", "Quản lý thực đơn và chiến lược cache-aside với Redis.")
        Component(paymentFacade, "Payment Gateway Facade", "Spring Component / Feign Client", "Đóng gói logic ký chữ ký số, gọi API thanh toán và xác thực chữ ký webhook.")
        Component(eventPublisher, "Order Event Publisher", "Spring Kafka Producer", "Chuyển đổi domain event thành message và phát lên Kafka (Outbox Pattern).")
        Component(orderRepo, "Order Repository", "Spring Data JPA", "Truy vấn và lưu trữ thực thể Order, OrderItem xuống PostgreSQL.")
        Component(menuRepo, "Menu Repository", "Spring Data JPA", "Truy vấn và lưu trữ thực thể Restaurant, MenuItem.")
    }

    Rel(apiGateway, orderCtrl, "Gọi API đơn hàng", "HTTPS / JSON")
    Rel(apiGateway, menuCtrl, "Gọi API thực đơn", "HTTPS / JSON")
    Rel(payment, webhookCtrl, "Gửi callback kết quả thanh toán", "HTTPS / JSON")

    Rel(orderCtrl, orderDomain, "Gọi xử lý đơn hàng")
    Rel(webhookCtrl, paymentFacade, "Xác thực chữ ký callback")
    Rel(webhookCtrl, orderDomain, "Cập nhật trạng thái đã thanh toán")
    Rel(menuCtrl, menuComponent, "Lấy/cập nhật thực đơn")

    Rel(orderDomain, menuComponent, "Kiểm tra món còn hàng & đơn giá")
    Rel(orderDomain, paymentFacade, "Tạo giao dịch thanh toán")
    Rel(orderDomain, orderRepo, "Lưu & truy vấn đơn hàng")
    Rel(orderDomain, eventPublisher, "Phát sự kiện OrderPlaced / OrderPaid")

    Rel(menuComponent, redis, "Đọc/ghi cache thực đơn", "Redis Protocol")
    Rel(menuComponent, menuRepo, "Đọc/ghi thực đơn khi cache miss")

    Rel(orderRepo, postgres, "Đọc/ghi bảng orders", "JDBC / SQL")
    Rel(menuRepo, postgres, "Đọc/ghi bảng menus", "JDBC / SQL")
    Rel(paymentFacade, payment, "Gọi API tạo thanh toán", "HTTPS / REST")
    Rel(eventPublisher, kafka, "Gửi message", "Kafka Protocol")
```

---

## 4. Hai cách nhóm Component phổ biến ở Level 3

Tùy theo kiến trúc code mà team đang theo đuổi, Component có thể được tổ chức theo 1 trong 2 kiểu:

1. **Theo tầng kỹ thuật (Layered / Hexagonal)**:
   - `Controller` → `Service / UseCase` → `Repository / Gateway Client`.
   - *Ưu điểm*: Rất khớp với cách chia package của Spring Boot / NestJS / .NET phổ biến.
2. **Theo tính năng / nghiệp vụ (Package by Feature / Vertical Slice / Modular Monolith)**:
   - `Order Module`, `Menu Module`, `Pricing Module`, `Notification Module`.
   - *Ưu điểm*: Sơ đồ ít hộp hơn, dễ thấy sự phụ thuộc giữa các miền nghiệp vụ, ít bị lỗi thời hơn khi đổi tên class nhỏ bên trong.

> **Lời khuyên của Simon Brown**: Đừng vẽ từng class đơn lẻ thành 1 Component nếu nó khiến sơ đồ phình lên 40–50 hộp! Một Component có thể đại diện cho **một tập 3–10 class** cùng thực hiện một trách nhiệm rõ ràng (ví dụ `Payment Gateway Facade` đại diện cho interface + VNPay client + Momo client + signature verifier).

---

## 5. Checklist tự kiểm tra Level 3

- [ ] Sơ đồ chỉ tập trung zoom vào **đúng 1 Container** duy nhất?
- [ ] Các thành phần bên ngoài Container (Database, Queue, API Gateway, External System) có khớp với Level 2 không?
- [ ] Đã tránh vẽ quá vụn thành hàng chục class DTO/Entity nhỏ nhặt chưa? (DTO/Entity để ở Level 4).
- [ ] Nhìn vào sơ đồ có phát hiện được **vòng phụ thuộc (circular dependency)** hoặc **God Component** (1 component nối với mọi thứ) không?
