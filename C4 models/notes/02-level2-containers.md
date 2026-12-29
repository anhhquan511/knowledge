# Level 2: Container Diagram (Sơ đồ Container)

> **Mục tiêu**: **Zoom in** vào bên trong *Software System* của Level 1 để thấy các **khối chạy độc lập (Containers)** cấu thành nên hệ thống, công nghệ của từng khối và cách chúng giao tiếp với nhau qua mạng hoặc tiến trình.

---

## 1. Cảnh báo quan trọng nhất: C4 Container ≠ Docker Container!

Đây là hiểu lầm phổ biến nhất của lập trình viên khi mới tiếp cận C4 Model:

> **Trong C4 Model, "Container" KHÔNG có nghĩa là Docker Container.** (Thuật ngữ C4 ra đời năm 2006–2011, trước cả khi Docker xuất hiện năm 2013!).

Trong C4 Model, **Container** là **bất kỳ thứ gì cần phải chạy (hoặc lưu trữ dữ liệu) để hệ thống phần mềm hoạt động** — cụ thể là một **đơn vị triển khai / thực thi độc lập** (*separately runnable / deployable unit*).

### Các ví dụ CHUẨN về C4 Container:
- **Ứng dụng phía Client**: Web Application (SSR như Next.js/Thymeleaf), Single-Page Application (React/Vue/Angular chạy trên trình duyệt), Mobile App (iOS/Android/Flutter), Desktop App, CLI tool.
- **Ứng dụng phía Server**: Backend Monolith (Spring Boot JAR), từng Microservice độc lập (Order Service, Payment Service), Serverless Function (AWS Lambda), Background Worker / Cron Job, API Gateway.
- **Kho lưu trữ & Hạ tầng dữ liệu**: Relational Database (PostgreSQL, MySQL), NoSQL (MongoDB), In-memory Cache (Redis), Search Engine (Elasticsearch), Object Storage (AWS S3), Message Broker / Event Bus (Kafka, RabbitMQ).

### Những thứ KHÔNG phải là C4 Container:
- Một file `.jar` thư viện nội bộ được nhúng chung vào cùng một tiến trình JVM (đó là **Component** hoặc library, không chạy độc lập).
- Docker, Kubernetes Pod, EC2 Instance, Load Balancer vật lý (đó là **Deployment Nodes** — thể hiện ở *Deployment Diagram*, không phải Level 2 Container).

> **Quy tắc kiểm tra nhanh**: *Nếu một phần mềm cần có process/runtime riêng hoặc phải giao tiếp qua mạng/IPC/file system với phần khác thì đó là 1 **Container**.*

---

## 2. Thông tin bắt buộc trên mỗi Container & Mũi tên

Khác với Level 1, ở Level 2 chúng ta **bắt buộc ghi rõ lựa chọn công nghệ (*Technology*)**:

1. **Tên Container**: Ngắn gọn, rõ vai trò (ví dụ: `API Application`, `Order Database`).
2. **Công nghệ (Technology)**: Ghi cụ thể (ví dụ: `Spring Boot / Java 17`, `React 18 / TypeScript`, `PostgreSQL 16`, `Apache Kafka`).
3. **Mô tả trách nhiệm**: 1–2 câu ngắn giải thích Container này làm gì.
4. **Nhãn mũi tên (Relationship + Protocol)**: Ghi rõ **làm gì** + **giao thức/định dạng** (ví dụ: `"Gửi yêu cầu đặt hàng [HTTPS / REST JSON]"`, `"Đọc/ghi đơn hàng [JDBC / TCP]"`, `"Phát sự kiện OrderCreated [Kafka Topic]"`).

---

## 3. Khi nào kiến trúc là Monolith vs Microservices ở Level 2?

- **Monolith**: Thường chỉ có 3–6 Container (ví dụ: `SPA Web App`, `Mobile App`, `Backend API Monolith`, `PostgreSQL DB`, `Redis Cache`). Sơ đồ rất gọn.
- **Microservices**: Mỗi microservice là 1 Container và database riêng của nó cũng là 1 Container.
  - *Mẹo*: Nếu hệ thống có 30+ microservices, đừng vẽ cả 30 dịch vụ vào 1 trang chằng chịt! Hãy **nhóm theo Bounded Context / Domain** thành nhiều Software System hoặc vẽ nhiều Container Diagram theo từng phân hệ.

---

## 4. Ví dụ minh họa (Zoom in vào Hệ thống FoodFast)

```mermaid
C4Container
    title Container Diagram — Hệ thống Đặt đồ ăn Online (FoodFast)

    Person(customer, "Khách hàng", "Người dùng đặt đồ ăn.")
    Person(merchant, "Chủ nhà hàng", "Quản lý thực đơn & đơn hàng.")

    System_Boundary(foodfast, "Hệ thống FoodFast") {
        Container(mobileApp, "Customer Mobile App", "Flutter (iOS & Android)", "Cho phép khách hàng tìm quán, đặt món và theo dõi tài xế.")
        Container(merchantWeb, "Merchant Web Portal", "React SPA / TypeScript", "Giao diện web giúp chủ nhà hàng quản lý menu và nhận đơn.")
        Container(apiGateway, "API Gateway", "Kong / NGINX", "Định tuyến request, xác thực JWT và rate limiting.")
        Container(orderService, "Order & Menu Service", "Java 17 / Spring Boot", "Quản lý thực đơn, giỏ hàng, vòng đời đơn hàng và điều phối thanh toán.")
        Container(dispatchWorker, "Dispatch Worker", "Go", "Tiêu thụ sự kiện đơn mới và tìm tài xế gần nhất.")
        ContainerDb(postgres, "Primary Database", "PostgreSQL 16", "Lưu trữ thông tin nhà hàng, thực đơn, người dùng và đơn hàng.")
        ContainerDb(redis, "Cache & Geo Store", "Redis", "Cache thực đơn phổ biến và lưu tọa độ thời gian thực của tài xế.")
        ContainerQueue(kafka, "Event Bus", "Apache Kafka", "Truyền tải sự kiện bất đồng bộ (OrderPlaced, OrderPaid, DriverAssigned).")
    }

    System_Ext(payment, "Cổng thanh toán", "VNPay / Momo")
    System_Ext(maps, "Google Maps API", "Tính khoảng cách & tuyến đường")
    System_Ext(fcm, "FCM / SMS Gateway", "Gửi thông báo đẩy và OTP")

    Rel(customer, mobileApp, "Sử dụng", "HTTPS")
    Rel(merchant, merchantWeb, "Sử dụng", "HTTPS")

    Rel(mobileApp, apiGateway, "Gọi API", "HTTPS / JSON")
    Rel(merchantWeb, apiGateway, "Gọi API", "HTTPS / JSON")

    Rel(apiGateway, orderService, "Chuyển tiếp request", "HTTP / REST")
    Rel(orderService, postgres, "Đọc/ghi dữ liệu nghiệp vụ", "JDBC / SQL")
    Rel(orderService, redis, "Đọc/ghi cache menu", "Redis Protocol")
    Rel(orderService, kafka, "Phát sự kiện đơn hàng", "Kafka Protocol")
    Rel(orderService, payment, "Khởi tạo thanh toán", "HTTPS / REST")

    Rel(dispatchWorker, kafka, "Lắng nghe sự kiện OrderPaid", "Kafka Protocol")
    Rel(dispatchWorker, redis, "Truy vấn tài xế gần nhất", "Redis GEO")
    Rel(dispatchWorker, maps, "Tính ETA và tuyến đường", "HTTPS / REST")
    Rel(dispatchWorker, fcm, "Gửi thông báo nhận đơn cho tài xế", "HTTPS / REST")
```

---

## 5. Lưu ý quan trọng khi vẽ Level 2

1. **Vẽ rõ ranh giới hệ thống (`System Boundary`)**: Đặt các Container thuộc hệ thống của bạn vào trong một khung nét đứt, để phân biệt ngay lập tức với `Person` và `External Systems` bên ngoài.
2. **Đừng vẽ chi tiết hạ tầng mạng quá mức**: Không cần vẽ Load Balancer, NAT Gateway, VPC, Firewall, Subnet ở Level 2 (chúng thuộc về *Deployment Diagram*). Ngoại lệ duy nhất là **API Gateway** hoặc **Reverse Proxy** nếu nó mang vai trò kiến trúc rõ ràng (như BFF, auth routing).
3. **Database Schema vs Database Server**: Nếu 2 service dùng chung 1 cụm PostgreSQL nhưng 2 schema tách biệt hoàn toàn, bạn có thể vẽ thành 2 `ContainerDb` (ghi rõ `PostgreSQL Schema`) để thể hiện rõ tính tách biệt dữ liệu.

---

## 6. Checklist tự kiểm tra Level 2

- [ ] Mọi Container trên hình đều là đơn vị **chạy/triển khai độc lập** hoặc **kho dữ liệu độc lập**?
- [ ] Mọi Container đều đã ghi rõ **Công nghệ (Technology)**?
- [ ] Mọi mũi tên đều ghi rõ **mục đích + giao thức** (HTTP/REST, gRPC, JDBC, Kafka...)?
- [ ] Đã có **khung ranh giới (System Boundary)** bao quanh các Container nội bộ chưa?
- [ ] Có khớp 100% với các Person và External System đã vẽ ở Level 1 không? (*Consistency check!*)
