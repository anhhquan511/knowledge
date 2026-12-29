/*
 * Structurizr DSL — ShopMini E-Commerce System
 *
 * Cách xem tương tác (Interactive Zoom In / Zoom Out):
 * 1. Truy cập https://structurizr.com/dsl và dán toàn bộ nội dung file này.
 * 2. Hoặc chạy cục bộ bằng Docker tại thư mục chứa file này:
 *      docker run -it --rm -p 8080:8080 -v "${PWD}:/usr/local/structurizr" structurizr/lite
 *    sau đó mở http://localhost:8080
 */

workspace "ShopMini E-Commerce" "Mô hình kiến trúc C4 (Level 1 -> Level 3 + Dynamic + Deployment) cho hệ thống ShopMini." {

    model {
        # --- People ---
        customer = person "Khách hàng" "Người mua tìm kiếm sản phẩm, đặt hàng và theo dõi giao nhận."
        admin = person "Quản trị viên / Vận hành" "Quản lý sản phẩm, tồn kho, khuyến mãi và đơn hàng."

        # --- External Software Systems ---
        paymentGateway = softwareSystem "Cổng thanh toán (VNPay)" "Xử lý thanh toán trực tuyến và gửi webhook kết quả." "External"
        shippingProvider = softwareSystem "Đơn vị vận chuyển (GHN)" "Tạo vận đơn và cập nhật trạng thái giao hàng." "External"
        emailService = softwareSystem "Dịch vụ Email (SendGrid)" "Gửi email xác nhận đơn hàng và hóa đơn." "External"

        # --- Main Software System ---
        shopmini = softwareSystem "Hệ thống ShopMini" "Nền tảng thương mại điện tử giúp mua bán trực tuyến và quản lý đơn hàng." {

            # --- Level 2: Containers ---
            storefront = container "Storefront Web App" "Website bán hàng cho khách (SSR tối ưu SEO)." "Next.js / React / TypeScript" "WebBrowser"
            adminPortal = container "Admin Portal" "Trang quản trị sản phẩm, kho và đơn hàng." "React SPA / TypeScript" "WebBrowser"
            apiGateway = container "API Gateway" "Định tuyến request, xác thực JWT và rate limiting." "Spring Cloud Gateway"

            catalogService = container "Catalog & Search Service" "Quản lý danh mục, sản phẩm, giá bán và tồn kho." "Java 17 / Spring Boot"
            orderService = container "Order & Checkout Service" "Quản lý giỏ hàng, đặt hàng và thanh toán." "Java 17 / Spring Boot" {

                # --- Level 3: Components bên trong Order & Checkout Service ---
                cartController = component "Cart Controller" "API quản lý giỏ hàng." "Spring MVC REST Controller"
                orderController = component "Order Controller" "API checkout, xem đơn và hủy đơn." "Spring MVC REST Controller"
                webhookController = component "Payment Webhook Controller" "Tiếp nhận IPN/Webhook từ VNPay." "Spring MVC REST Controller"

                cartService = component "Cart Management" "Quản lý trạng thái giỏ hàng trên Redis." "Spring Service"
                checkoutOrchestrator = component "Checkout Orchestrator" "Điều phối quy trình đặt hàng, idempotency, giữ kho và thanh toán." "Spring Service"
                pricingEngine = component "Pricing & Voucher Engine" "Tính tổng tiền, áp mã giảm giá và phí ship." "Domain Component"
                catalogClient = component "Catalog HTTP Client" "Gọi Catalog Service để lấy giá và giữ tồn kho." "OpenFeign / RestClient"
                paymentAdapter = component "Payment Gateway Adapter" "Tạo URL thanh toán và xác thực chữ ký HMAC." "Spring Component"
                orderRepo = component "Order Repository" "Truy vấn và lưu trữ Order + OutboxEvent." "Spring Data JPA"
                outboxPublisher = component "Outbox Event Relay" "Đọc bảng outbox_events và phát lên Kafka." "Spring Scheduled"
            }

            notificationWorker = container "Notification & Shipping Worker" "Xử lý bất đồng bộ việc gửi email và tạo vận đơn GHN." "Java 17 / Spring Boot"

            catalogDb = container "Catalog Database" "Lưu danh mục, sản phẩm và tồn kho." "PostgreSQL 16" "Database"
            orderDb = container "Order Database" "Lưu đơn hàng, thanh toán và outbox events." "PostgreSQL 16" "Database"
            redis = container "Cache & Cart Store" "Lưu giỏ hàng tạm, idempotency key và cache sản phẩm." "Redis 7" "Database"
            kafka = container "Event Broker" "Kênh truyền sự kiện bất đồng bộ (OrderPaid, OrderCancelled)." "Apache Kafka" "Queue"
        }

        # --- Relationships (People -> Containers) ---
        customer -> storefront "Tìm sản phẩm, đặt hàng và theo dõi đơn" "HTTPS"
        admin -> adminPortal "Quản lý sản phẩm, kho và xử lý đơn" "HTTPS"

        # --- Relationships (Container <-> Container) ---
        storefront -> apiGateway "Gọi REST API" "HTTPS / JSON"
        adminPortal -> apiGateway "Gọi Admin API" "HTTPS / JSON"

        apiGateway -> catalogService "Định tuyến /api/products/*" "HTTP / REST"
        apiGateway -> cartController "Định tuyến /api/cart/*" "HTTP / JSON"
        apiGateway -> orderController "Định tuyến /api/orders/*" "HTTP / JSON"

        catalogService -> catalogDb "Đọc/ghi sản phẩm & tồn kho" "JDBC"
        catalogService -> redis "Cache chi tiết sản phẩm" "Redis Protocol"

        notificationWorker -> kafka "Lắng nghe sự kiện OrderPaid" "Kafka Protocol"
        notificationWorker -> shippingProvider "Tạo vận đơn giao hàng" "HTTPS / REST"
        notificationWorker -> emailService "Gửi email xác nhận đơn hàng" "HTTPS / REST"

        # --- Relationships (Components inside Order Service) ---
        paymentGateway -> webhookController "Gửi IPN callback kết quả thanh toán" "HTTPS / JSON"

        cartController -> cartService "Cập nhật giỏ hàng"
        orderController -> checkoutOrchestrator "Thực hiện checkout / hủy đơn"
        webhookController -> paymentAdapter "Xác thực chữ ký IPN"
        webhookController -> checkoutOrchestrator "Cập nhật kết quả thanh toán"

        cartService -> redis "Đọc/ghi giỏ hàng" "Redis Protocol"
        checkoutOrchestrator -> cartService "Lấy & xóa giỏ hàng"
        checkoutOrchestrator -> redis "Kiểm tra idempotency key" "Redis Protocol"
        checkoutOrchestrator -> catalogClient "Lấy giá & giữ tồn kho"
        checkoutOrchestrator -> pricingEngine "Tính tổng tiền & áp voucher"
        checkoutOrchestrator -> paymentAdapter "Khởi tạo giao dịch thanh toán"
        checkoutOrchestrator -> orderRepo "Lưu đơn hàng + OutboxEvent"

        catalogClient -> catalogService "Gọi reserveStock()" "HTTP / gRPC"
        paymentAdapter -> paymentGateway "Tạo giao dịch thanh toán" "HTTPS / REST"
        orderRepo -> orderDb "Đọc/ghi bảng orders & outbox" "JDBC"
        outboxPublisher -> orderRepo "Đọc outbox events chưa gửi"
        outboxPublisher -> kafka "Phát sự kiện OrderPaid" "Kafka Protocol"

        # --- Deployment Model (Production on AWS) ---
        production = deploymentEnvironment "Production" {
            deploymentNode "Trình duyệt khách hàng" "Chrome / Safari / Edge" {
                containerInstance storefront
            }

            deploymentNode "AWS Cloud — ap-southeast-1" "Production VPC" {
                deploymentNode "Amazon EKS Cluster" "Kubernetes 1.30" {
                    deploymentNode "Gateway Deployment (x2 pods)" "Docker / JDK 17" {
                        containerInstance apiGateway
                    }
                    deploymentNode "Order Deployment (x3 pods)" "Docker / JDK 17" {
                        containerInstance orderService
                    }
                    deploymentNode "Catalog Deployment (x2 pods)" "Docker / JDK 17" {
                        containerInstance catalogService
                    }
                    deploymentNode "Worker Deployment (x2 pods)" "Docker / JDK 17" {
                        containerInstance notificationWorker
                    }
                }

                deploymentNode "Amazon RDS Multi-AZ" "PostgreSQL 16" {
                    containerInstance orderDb
                    containerInstance catalogDb
                }

                deploymentNode "Amazon ElastiCache" "Redis 7" {
                    containerInstance redis
                }

                deploymentNode "Amazon MSK" "Apache Kafka (3 Brokers)" {
                    containerInstance kafka
                }
            }
        }
    }

    views {
        # Level 1: System Context View
        systemContext shopmini "Level1_Context" "Bức tranh toàn cảnh hệ thống ShopMini." {
            include *
            autoLayout
        }

        # Level 2: Container View
        container shopmini "Level2_Containers" "Kiến trúc cấp Container của ShopMini." {
            include *
            autoLayout
        }

        # Level 3: Component View (Order Service)
        component orderService "Level3_OrderService_Components" "Cấu trúc các Component bên trong Order & Checkout Service." {
            include *
            autoLayout
        }

        # Supplementary: Dynamic View (Checkout Flow)
        dynamic shopmini "Dynamic_Checkout" "Luồng đặt hàng và xác nhận thanh toán." {
            storefront -> apiGateway "1. Gửi POST /api/orders"
            apiGateway -> orderService "2. Chuyển tiếp request đã xác thực"
            orderService -> catalogService "3. Giữ tồn kho (Reserve Stock)"
            orderService -> orderDb "4. Lưu Order (PENDING_PAYMENT)"
            orderService -> paymentGateway "5. Tạo URL thanh toán VNPay"
            paymentGateway -> orderService "6. Gửi IPN callback báo PAID"
            orderService -> kafka "7. Phát sự kiện OrderPaid"
            notificationWorker -> kafka "8. Tiêu thụ OrderPaid để tạo vận đơn & gửi email"
            autoLayout
        }

        # Supplementary: Deployment View (Production)
        deployment shopmini "Production" "Deployment_Production" "Kiến trúc triển khai Production trên AWS." {
            include *
            autoLayout
        }

        # Styling chuẩn C4
        styles {
            element "Person" {
                shape Person
                background #08427b
                color #ffffff
            }
            element "Software System" {
                background #1168bd
                color #ffffff
            }
            element "External" {
                background #999999
                color #ffffff
            }
            element "Container" {
                background #438dd5
                color #ffffff
            }
            element "Component" {
                background #85bbf0
                color #000000
            }
            element "Database" {
                shape Cylinder
            }
            element "Queue" {
                shape Pipe
            }
            element "WebBrowser" {
                shape WebBrowser
            }
        }
    }
}
