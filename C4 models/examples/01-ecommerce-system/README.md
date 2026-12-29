# Case Study 1: Hệ thống Thương mại Điện tử (ShopMini) — Đầy đủ 4 cấp độ C4

Ví dụ thực tế đi xuyên suốt từ **Level 1 (Context)** → **Level 2 (Containers)** → **Level 3 (Components)** → **Level 4 (Code / Classes)**, kèm theo **Dynamic Diagram** và **Deployment Diagram** cho cùng một hệ thống.

> **File mã nguồn Diagrams-as-Code đi kèm:**
> - [workspace.dsl](./workspace.dsl) — Structurizr DSL (Model-as-Code đầy đủ, chạy trực tiếp tại `structurizr.com/dsl` hoặc Docker `structurizr/lite`)
> - [c4-plantuml.puml](./c4-plantuml.puml) — Mã nguồn C4-PlantUML

---

## Bối cảnh bài toán

**ShopMini** là nền tảng thương mại điện tử tầm trung với các yêu cầu:
- **Khách hàng** duyệt sản phẩm, tìm kiếm nhanh, thêm giỏ hàng, thanh toán online (VNPay / Stripe) và theo dõi đơn hàng.
- **Nhân viên vận hành / Quản trị viên** quản lý danh mục sản phẩm, tồn kho và xử lý vận đơn.
- Hệ thống cần tích hợp **Cổng thanh toán**, **Đơn vị vận chuyển (GHN)** và **Dịch vụ Email (SendGrid)**.
- Kiến trúc mục tiêu: **Modular Backend + Event-driven** (dễ bảo trì, chịu tải tốt khi flash sale).

---

## Level 1: System Context Diagram

Nhìn hệ thống **ShopMini** như một hộp đen duy nhất giữa người dùng và các đối tác bên ngoài:

```mermaid
C4Context
    title Level 1: System Context Diagram — ShopMini E-Commerce

    Person(customer, "Khách hàng", "Người mua tìm kiếm sản phẩm, đặt hàng và theo dõi giao nhận.")
    Person(admin, "Quản trị viên / Vận hành", "Quản lý sản phẩm, tồn kho, khuyến mãi và đơn hàng.")

    System(shopmini, "Hệ thống ShopMini", "Nền tảng thương mại điện tử giúp mua bán sản phẩm trực tuyến và quản lý đơn hàng.")

    System_Ext(paymentGateway, "Cổng thanh toán (VNPay)", "Xử lý thanh toán trực tuyến và gửi kết quả giao dịch qua webhook.")
    System_Ext(shippingProvider, "Đơn vị vận chuyển (GHN)", "Tiếp nhận yêu cầu tạo vận đơn và cập nhật trạng thái giao hàng.")
    System_Ext(emailService, "Dịch vụ Email (SendGrid)", "Gửi email xác nhận đơn hàng, hóa đơn và thông báo giao hàng.")

    Rel(customer, shopmini, "Tìm sản phẩm, đặt hàng, theo dõi đơn")
    Rel(admin, shopmini, "Quản lý sản phẩm, kho và xử lý đơn")

    Rel(shopmini, paymentGateway, "Tạo giao dịch thanh toán & nhận kết quả")
    Rel(shopmini, shippingProvider, "Tạo vận đơn & nhận trạng thái giao hàng")
    Rel(shopmini, emailService, "Gửi email giao dịch cho khách hàng")
```

**Điểm đáng chú ý ở Level 1:**
- Không hề nhắc tới React, Java, PostgreSQL, Redis hay Kafka.
- PM, BA và khách hàng đọc trong 15 giây là hiểu toàn bộ phạm vi dự án và 3 đối tác bên thứ 3 cần làm việc cùng.

---

## Level 2: Container Diagram

Zoom vào bên trong hộp `Hệ thống ShopMini` để thấy các đơn vị chạy độc lập (**Containers**), tech stack và giao thức giao tiếp:

```mermaid
C4Container
    title Level 2: Container Diagram — ShopMini E-Commerce

    Person(customer, "Khách hàng", "Mua sắm trực tuyến.")
    Person(admin, "Quản trị viên", "Vận hành hệ thống.")

    System_Boundary(shopmini, "Hệ thống ShopMini") {
        Container(storefront, "Storefront Web App", "Next.js / React / TypeScript", "Website bán hàng cho khách (SSR giúp chuẩn SEO).")
        Container(adminPortal, "Admin Portal", "React SPA / TypeScript", "Trang quản trị sản phẩm, kho và đơn hàng.")
        Container(apiGateway, "API Gateway", "NGINX / Spring Cloud Gateway", "Điểm vào thống nhất: định tuyến, xác thực JWT, rate limiting.")

        Container(catalogService, "Catalog & Search Service", "Java 17 / Spring Boot", "Quản lý danh mục, sản phẩm, giá bán và tìm kiếm nhanh.")
        Container(orderService, "Order & Checkout Service", "Java 17 / Spring Boot", "Quản lý giỏ hàng, giữ tồn kho, đặt hàng và tích hợp thanh toán.")
        Container(notificationWorker, "Notification & Shipping Worker", "Java 17 / Spring Boot", "Xử lý bất đồng bộ: gửi email xác nhận và tạo vận đơn GHN.")

        ContainerDb(catalogDb, "Catalog Database", "PostgreSQL 16", "Lưu thông tin sản phẩm, danh mục và tồn kho.")
        ContainerDb(orderDb, "Order Database", "PostgreSQL 16", "Lưu đơn hàng, chi tiết đơn và lịch sử giao dịch thanh toán.")
        ContainerDb(redis, "Cache & Cart Store", "Redis 7", "Lưu giỏ hàng tạm thời và cache trang sản phẩm.")
        ContainerQueue(kafka, "Event Broker", "Apache Kafka", "Kênh truyền sự kiện miền: OrderPaid, OrderCancelled, StockReserved.")
    }

    System_Ext(paymentGateway, "Cổng thanh toán (VNPay)", "Xử lý thanh toán.")
    System_Ext(shippingProvider, "Đơn vị vận chuyển (GHN)", "Tạo vận đơn & giao hàng.")
    System_Ext(emailService, "Dịch vụ Email (SendGrid)", "Gửi email giao dịch.")

    Rel(customer, storefront, "Truy cập & mua hàng", "HTTPS")
    Rel(admin, adminPortal, "Quản trị hệ thống", "HTTPS")

    Rel(storefront, apiGateway, "Gọi REST API", "HTTPS / JSON")
    Rel(adminPortal, apiGateway, "Gọi Admin API", "HTTPS / JSON")

    Rel(apiGateway, catalogService, "Định tuyến /api/products/*", "HTTP / REST")
    Rel(apiGateway, orderService, "Định tuyến /api/orders/*, /api/cart/*", "HTTP / REST")

    Rel(catalogService, catalogDb, "Đọc/ghi sản phẩm & tồn kho", "JDBC")
    Rel(catalogService, redis, "Cache danh mục & chi tiết sản phẩm", "Redis Protocol")

    Rel(orderService, orderDb, "Đọc/ghi đơn hàng & thanh toán", "JDBC")
    Rel(orderService, redis, "Lưu/đọc giỏ hàng & khóa chống double-submit", "Redis Protocol")
    Rel(orderService, catalogService, "Kiểm tra giá & giữ tồn kho", "HTTP / gRPC")
    Rel(orderService, paymentGateway, "Tạo giao dịch thanh toán", "HTTPS / REST")
    Rel(orderService, kafka, "Phát sự kiện OrderPaid", "Kafka Protocol")

    Rel(notificationWorker, kafka, "Lắng nghe sự kiện OrderPaid", "Kafka Protocol")
    Rel(notificationWorker, shippingProvider, "Tạo vận đơn giao hàng", "HTTPS / REST")
    Rel(notificationWorker, emailService, "Gửi email xác nhận đơn", "HTTPS / REST")
```

**Điểm đáng chú ý ở Level 2:**
- **Database-per-service**: `Catalog Database` và `Order Database` tách riêng để tránh coupling ở tầng dữ liệu.
- **Tách luồng đồng bộ & bất đồng bộ**: Đặt hàng và thanh toán đi đồng bộ; gửi email và tạo vận đơn GHN được đẩy qua **Kafka** cho `Notification & Shipping Worker` xử lý để nếu GHN hay SendGrid chậm/lỗi cũng không làm treo trải nghiệm đặt hàng.

---

## Level 3: Component Diagram

Zoom vào Container trọng yếu nhất: **`Order & Checkout Service` (Java 17 / Spring Boot)**:

```mermaid
C4Component
    title Level 3: Component Diagram — Order & Checkout Service

    Container(apiGateway, "API Gateway", "Spring Cloud Gateway", "Chuyển tiếp HTTP request.")
    Container(catalogService, "Catalog Service", "Spring Boot", "Kiểm tra giá và giữ tồn kho.")
    ContainerDb(orderDb, "Order Database", "PostgreSQL 16", "Lưu trữ đơn hàng & thanh toán.")
    ContainerDb(redis, "Cache & Cart Store", "Redis 7", "Lưu giỏ hàng và idempotency key.")
    ContainerQueue(kafka, "Event Broker", "Apache Kafka", "Kênh sự kiện bất đồng bộ.")
    System_Ext(paymentGateway, "Cổng thanh toán (VNPay)", "Xử lý thanh toán.")

    Container_Boundary(orderService, "Order & Checkout Service (Spring Boot)") {
        Component(cartController, "Cart Controller", "Spring MVC REST", "API thêm/sửa/xóa sản phẩm trong giỏ hàng.")
        Component(orderController, "Order Controller", "Spring MVC REST", "API checkout, xem chi tiết đơn và hủy đơn.")
        Component(webhookController, "Payment Webhook Controller", "Spring MVC REST", "Tiếp nhận IPN/Webhook kết quả thanh toán từ VNPay.")

        Component(cartService, "Cart Management", "Spring Service", "Quản lý trạng thái giỏ hàng người dùng trên Redis.")
        Component(checkoutOrchestrator, "Checkout Orchestrator", "Spring Service", "Điều phối quy trình đặt hàng: idempotency, kiểm giá, giữ kho, tính giảm giá, tạo đơn & khởi tạo thanh toán.")
        Component(pricingEngine, "Pricing & Voucher Engine", "Domain Component", "Áp dụng mã giảm giá, tính phí ship và tổng thanh toán.")
        Component(catalogClient, "Catalog HTTP Client", "OpenFeign / RestClient", "Gọi sang Catalog Service để lấy giá mới nhất và giữ tồn kho.")
        Component(paymentAdapter, "Payment Gateway Adapter", "Spring Component", "Đóng gói chuẩn tích hợp VNPay (tạo link thanh toán & xác thực chữ ký HMAC).")
        Component(orderRepo, "Order Repository", "Spring Data JPA", "Lưu trữ Order, OrderItem, PaymentTransaction và OutboxEvent.")
        Component(outboxPublisher, "Outbox Event Relay", "Scheduled Component", "Đọc bảng outbox_events trong Order DB và phát chắc chắn lên Kafka.")
    }

    Rel(apiGateway, cartController, "Gọi /api/cart/*", "HTTP / JSON")
    Rel(apiGateway, orderController, "Gọi /api/orders/*", "HTTP / JSON")
    Rel(paymentGateway, webhookController, "Gửi IPN callback", "HTTPS / JSON")

    Rel(cartController, cartService, "Cập nhật giỏ hàng")
    Rel(orderController, checkoutOrchestrator, "Thực hiện checkout / hủy đơn")
    Rel(webhookController, paymentAdapter, "Xác thực chữ ký IPN")
    Rel(webhookController, checkoutOrchestrator, "Xác nhận thanh toán thành công/thất bại")

    Rel(cartService, redis, "Đọc/ghi giỏ hàng", "Redis Protocol")
    Rel(checkoutOrchestrator, cartService, "Lấy & xóa giỏ hàng sau checkout")
    Rel(checkoutOrchestrator, redis, "Kiểm tra idempotency key", "Redis Protocol")
    Rel(checkoutOrchestrator, catalogClient, "Lấy giá & giữ tồn kho")
    Rel(checkoutOrchestrator, pricingEngine, "Tính tổng tiền & áp dụng voucher")
    Rel(checkoutOrchestrator, paymentAdapter, "Tạo URL thanh toán")
    Rel(checkoutOrchestrator, orderRepo, "Lưu đơn hàng + OutboxEvent trong 1 transaction")

    Rel(catalogClient, catalogService, "Gọi reserveStock()", "HTTP / gRPC")
    Rel(paymentAdapter, paymentGateway, "Gọi API thanh toán", "HTTPS / REST")
    Rel(orderRepo, orderDb, "Đọc/ghi SQL", "JDBC")
    Rel(outboxPublisher, orderRepo, "Đọc các sự kiện chưa gửi")
    Rel(outboxPublisher, kafka, "Phát sự kiện OrderPaid", "Kafka Protocol")
```

**Điểm đáng chú ý ở Level 3:**
- Thể hiện rõ **Transactional Outbox Pattern** (`orderRepo` + `outboxPublisher`): tránh trường hợp lưu DB thành công nhưng gửi Kafka thất bại.
- Tách riêng `Pricing & Voucher Engine` là **Pure Domain Component** không dính DB/HTTP → dễ viết Unit Test cực nhanh.

---

## Level 4: Code / Classes Diagram

Zoom vào Component **`Pricing & Voucher Engine`** (áp dụng **Strategy Pattern** + **SOLID OCP/DIP** để dễ thêm loại khuyến mãi mới):

```mermaid
classDiagram
    direction TB

    class PricingEngine {
        -List~DiscountRule~ discountRules
        -ShippingFeeCalculator shippingCalculator
        +calculate(CartSnapshot cart, Voucher voucher) PriceBreakdown
    }

    class DiscountRule {
        <<interface>>
        +supports(VoucherType type) boolean
        +calculateDiscount(BigDecimal subtotal, Voucher voucher) BigDecimal
    }

    class PercentageDiscountRule {
        +supports(VoucherType type) boolean
        +calculateDiscount(BigDecimal subtotal, Voucher voucher) BigDecimal
    }

    class FixedAmountDiscountRule {
        +supports(VoucherType type) boolean
        +calculateDiscount(BigDecimal subtotal, Voucher voucher) BigDecimal
    }

    class FreeShippingDiscountRule {
        +supports(VoucherType type) boolean
        +calculateDiscount(BigDecimal subtotal, Voucher voucher) BigDecimal
    }

    class ShippingFeeCalculator {
        <<interface>>
        +calculateFee(Address destination, int totalWeightGrams) BigDecimal
    }

    class Voucher {
        -String code
        -VoucherType type
        -BigDecimal value
        -BigDecimal maxDiscount
        -BigDecimal minOrderAmount
        -Instant expiresAt
        +isEligibleFor(BigDecimal subtotal, Instant now) boolean
    }

    class PriceBreakdown {
        <<record>>
        +BigDecimal subtotal
        +BigDecimal discountAmount
        +BigDecimal shippingFee
        +BigDecimal finalTotal
    }

    PricingEngine --> DiscountRule : applies matching
    PricingEngine --> ShippingFeeCalculator : computes shipping
    PricingEngine ..> Voucher : validates
    PricingEngine ..> PriceBreakdown : returns
    PercentageDiscountRule ..|> DiscountRule : implements
    FixedAmountDiscountRule ..|> DiscountRule : implements
    FreeShippingDiscountRule ..|> DiscountRule : implements
```

---

## Sơ đồ bổ trợ 1: Dynamic Diagram (Luồng Checkout & Thanh toán)

Diễn giải thứ tự từng bước khi khách hàng bấm **"Đặt hàng"** và thanh toán thành công:

```mermaid
C4Dynamic
    title Dynamic Diagram — Luồng Đặt hàng & Xác nhận thanh toán (ShopMini)

    Container(storefront, "Storefront Web App", "Next.js")
    Container(orderService, "Order Service", "Spring Boot")
    Container(catalogService, "Catalog Service", "Spring Boot")
    ContainerDb(orderDb, "Order Database", "PostgreSQL")
    System_Ext(paymentGateway, "VNPay", "Cổng thanh toán")
    ContainerQueue(kafka, "Event Broker", "Kafka")
    Container(worker, "Notification & Shipping Worker", "Spring Boot")

    Rel(storefront, orderService, "1. POST /api/orders (Idempotency-Key)", "HTTPS")
    Rel(orderService, catalogService, "2. Giữ tồn kho (Reserve Stock)", "HTTP / gRPC")
    Rel(orderService, orderDb, "3. Lưu Order (PENDING_PAYMENT)", "JDBC")
    Rel(orderService, paymentGateway, "4. Tạo URL thanh toán VNPay", "HTTPS")
    Rel(paymentGateway, orderService, "5. Gửi IPN Webhook báo đã thanh toán", "HTTPS")
    Rel(orderService, orderDb, "6. Cập nhật PAID + ghi OutboxEvent", "JDBC")
    Rel(orderService, kafka, "7. Outbox Relay phát sự kiện OrderPaid", "Kafka")
    Rel(worker, kafka, "8. Nhận sự kiện OrderPaid để gửi Email & tạo đơn GHN", "Kafka")
```

---

## Sơ đồ bổ trợ 2: Deployment Diagram (Triển khai trên AWS)

```mermaid
C4Deployment
    title Deployment Diagram — ShopMini Production (AWS)

    Deployment_Node(browser, "Trình duyệt khách hàng", "Chrome / Safari / Edge") {
        Container(storefrontClient, "Storefront UI (Hydrated)", "React / Next.js Client", "Hiển thị giao diện người dùng.")
    }

    Deployment_Node(aws, "AWS Cloud — ap-southeast-1", "Production Account") {
        Deployment_Node(edge, "Edge / CDN", "Amazon CloudFront + AWS WAF") {
            Container(cdn, "CDN & WAF", "CloudFront", "Cache tài nguyên tĩnh và chống DDoS/SQLi.")
        }

        Deployment_Node(eks, "Amazon EKS Cluster (Private Subnets)", "Kubernetes 1.30") {
            Deployment_Node(webPods, "Next.js SSR Pods (x2)", "Docker / Node 20") {
                Container(storefrontSsr, "Storefront Web App", "Next.js SSR", "Render SSR các trang sản phẩm.")
            }
            Deployment_Node(gwPods, "Gateway Pods (x2)", "Docker / JDK 17") {
                Container(apiGateway, "API Gateway", "Spring Cloud Gateway", "Định tuyến và xác thực.")
            }
            Deployment_Node(orderPods, "Order Pods (x3 — HPA)", "Docker / JDK 17") {
                Container(orderService, "Order & Checkout Service", "Spring Boot", "Xử lý đơn hàng.")
            }
            Deployment_Node(catalogPods, "Catalog Pods (x2)", "Docker / JDK 17") {
                Container(catalogService, "Catalog Service", "Spring Boot", "Quản lý sản phẩm.")
            }
            Deployment_Node(workerPods, "Worker Pods (x2)", "Docker / JDK 17") {
                Container(worker, "Notification & Shipping Worker", "Spring Boot", "Gửi email & tạo đơn GHN.")
            }
        }

        Deployment_Node(managedData, "Managed Data Services (Private Data Subnet)", "Multi-AZ") {
            Deployment_Node(rds, "Amazon RDS Multi-AZ", "PostgreSQL 16") {
                ContainerDb(orderDb, "Order Database", "PostgreSQL", "Dữ liệu đơn hàng.")
                ContainerDb(catalogDb, "Catalog Database", "PostgreSQL", "Dữ liệu sản phẩm.")
            }
            Deployment_Node(elasticache, "Amazon ElastiCache", "Redis 7 Replication Group") {
                ContainerDb(redis, "Cache & Cart Store", "Redis", "Cache và giỏ hàng.")
            }
            Deployment_Node(msk, "Amazon MSK", "Apache Kafka (3 Brokers)") {
                ContainerQueue(kafka, "Event Broker", "Kafka", "Truyền sự kiện bất đồng bộ.")
            }
        }
    }

    Rel(storefrontClient, cdn, "Truy cập web", "HTTPS")
    Rel(cdn, storefrontSsr, "Forward SSR request", "HTTPS")
    Rel(cdn, apiGateway, "Forward /api/*", "HTTPS")
    Rel(apiGateway, orderService, "Định tuyến nội bộ", "HTTP")
    Rel(apiGateway, catalogService, "Định tuyến nội bộ", "HTTP")
    Rel(orderService, orderDb, "Đọc/ghi", "JDBC / SSL")
    Rel(orderService, redis, "Đọc/ghi giỏ hàng", "TLS")
    Rel(orderService, kafka, "Phát sự kiện", "SASL/SSL")
    Rel(catalogService, catalogDb, "Đọc/ghi", "JDBC / SSL")
    Rel(catalogService, redis, "Cache sản phẩm", "TLS")
    Rel(worker, kafka, "Tiêu thụ sự kiện", "SASL/SSL")
```
