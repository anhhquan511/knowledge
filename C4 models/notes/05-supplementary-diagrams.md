# Các sơ đồ bổ trợ trong C4 Model (Supplementary Diagrams)

4 sơ đồ cốt lõi (`Context`, `Containers`, `Components`, `Code`) mô tả **cấu trúc tĩnh (Static Structure)** của một hệ thống phần mềm. Tuy nhiên, trong thực tế bạn thường cần trả lời thêm 3 câu hỏi nữa:

1. Toàn công ty/tập đoàn có những hệ thống nào đang kết nối với nhau? → **System Landscape Diagram**
2. Khi một nghiệp vụ xảy ra, các bước chạy theo thứ tự 1 → 2 → 3 → 4 ra sao? → **Dynamic Diagram**
3. Các Container này được triển khai thực tế lên AWS / Kubernetes / Docker / Server nào? → **Deployment Diagram**

---

## 1. System Landscape Diagram (Toàn cảnh hệ thống doanh nghiệp)

- **Vị trí**: Nằm **trên cả Level 1** (có thể coi là "Level 0").
- **Nội dung**: Vẽ tất cả (hoặc một cụm) các *Software Systems* thuộc cùng một doanh nghiệp trong một khung `Enterprise Boundary`, cùng với người dùng và các hệ thống đối tác bên ngoài.
- **Khi nào dùng**: Enterprise Architecture, lập bản đồ tích hợp giữa nhiều sản phẩm/đội ngũ (ví dụ: hệ thống Bán hàng, Kho vận, Kế toán, CRM, Loyalty trong cùng một công ty).

```mermaid
C4Context
    title System Landscape Diagram — Hệ sinh thái Bán lẻ ABC Corp

    Person(customer, "Khách hàng", "Mua sắm online và tại cửa hàng.")
    Person(staff, "Nhân viên vận hành", "Quản lý kho, đơn hàng và CSKH.")

    Enterprise_Boundary(abc, "ABC Retail Enterprise") {
        System(ecommerce, "Hệ thống E-Commerce", "Website & App bán hàng trực tuyến.")
        System(pos, "Hệ thống POS", "Phần mềm bán hàng tại quầy.")
        System(wms, "Hệ thống Quản lý Kho (WMS)", "Quản lý tồn kho, nhập xuất và đóng gói.")
        System(crm, "Hệ thống CRM & Loyalty", "Quản lý điểm thưởng và chăm sóc khách hàng.")
        System(erp, "Hệ thống ERP / Kế toán", "Quản lý công nợ, hóa đơn và báo cáo tài chính.")
    }

    System_Ext(payment, "Cổng thanh toán", "VNPay / Momo / Visa")
    System_Ext(shipping, "Đơn vị vận chuyển", "GHN / GHTK")

    Rel(customer, ecommerce, "Mua hàng online")
    Rel(staff, pos, "Thanh toán tại quầy")
    Rel(staff, wms, "Xử lý xuất/nhập kho")

    Rel(ecommerce, payment, "Thanh toán online")
    Rel(ecommerce, wms, "Kiểm tra tồn kho & tạo phiếu xuất")
    Rel(ecommerce, crm, "Tích điểm & áp mã ưu đãi")
    Rel(pos, wms, "Trừ tồn kho trực tiếp")
    Rel(pos, crm, "Tích điểm thành viên")
    Rel(wms, shipping, "Tạo vận đơn giao hàng")
    Rel(wms, erp, "Đồng bộ chứng từ xuất kho")
    Rel(ecommerce, erp, "Đồng bộ doanh thu & xuất hóa đơn điện tử")
```

---

## 2. Dynamic Diagram (Sơ đồ tương tác động)

- **Bản chất**: Giống như một phiên bản gọn nhẹ của UML Communication / Sequence Diagram nhưng dùng **đúng các phần tử đã định nghĩa ở Level 2 (Containers)** hoặc **Level 3 (Components)**.
- **Nội dung**: Đánh số thứ tự `1, 2, 3...` trên các mũi tên để kể lại câu chuyện **một luồng nghiệp vụ cụ thể** (ví dụ: *"Luồng đăng nhập"*, *"Luồng đặt hàng và trừ tồn kho"*, *"Luồng xử lý hoàn tiền"*).
- **Khi nào dùng**: Khi sơ đồ tĩnh có nhiều mũi tên đan xen, người đọc không biết cái nào gọi trước, cái nào gọi sau, cái nào đồng bộ (*sync*) hay bất đồng bộ (*async*).

```mermaid
C4Dynamic
    title Dynamic Diagram — Luồng Khách hàng đặt món & thanh toán (FoodFast)

    Container(mobileApp, "Customer Mobile App", "Flutter")
    Container(apiGateway, "API Gateway", "Kong")
    Container(orderService, "Order Service", "Spring Boot")
    ContainerDb(postgres, "Primary Database", "PostgreSQL")
    ContainerQueue(kafka, "Event Bus", "Apache Kafka")
    System_Ext(payment, "VNPay", "Cổng thanh toán")

    Rel(mobileApp, apiGateway, "1. Gửi POST /orders", "HTTPS / JSON")
    Rel(apiGateway, orderService, "2. Chuyển tiếp request đã xác thực JWT", "HTTP / REST")
    Rel(orderService, postgres, "3. Lưu đơn hàng trạng thái PENDING_PAYMENT", "JDBC")
    Rel(orderService, payment, "4. Yêu cầu tạo link thanh toán", "HTTPS / REST")
    Rel(orderService, kafka, "5. Phát sự kiện OrderCreated", "Async / Kafka")
```

> **Mẹo**: Nếu luồng có nhiều nhánh rẽ (`alt / if-else`), vòng lặp (`loop`), hoặc cần thể hiện rõ timeline trả về (*response*) cho từng bước, bạn hoàn toàn có thể kết hợp thêm một **UML Sequence Diagram** song song với C4!

---

## 3. Deployment Diagram (Sơ đồ Triển khai)

- **Bản chất**: Ánh xạ các **Container (từ Level 2)** vào các **Deployment Nodes (nút hạ tầng thực tế)** — đây mới là nơi **Docker, Kubernetes, AWS EC2, RDS, CloudFront, VPC** xuất hiện đúng chỗ!
- **Nội dung**:
  - **Deployment Node**: Máy chủ vật lý, VM, Cloud Region, VPC, Kubernetes Cluster, Pod, Docker Container, trình duyệt của người dùng, điện thoại iOS/Android.
  - **Container Instance**: Phiên bản thực tế của Container chạy bên trong Deployment Node đó (kèm số lượng replica nếu cần, ví dụ `x3 instances`).
  - **Infrastructure Node**: Thành phần hạ tầng hỗ trợ như Load Balancer, DNS, CDN, Firewall.
- **Khi nào dùng**: Trao đổi với DevOps / SRE / Cloud Architect, thiết kế High Availability (HA), phân tích chi phí cloud, review bảo mật mạng (Public vs Private Subnet).

```mermaid
C4Deployment
    title Deployment Diagram — Môi trường Production trên AWS (FoodFast)

    Deployment_Node(phone, "Điện thoại khách hàng", "iOS / Android") {
        Container(mobileApp, "Customer Mobile App", "Flutter", "Ứng dụng đặt món.")
    }

    Deployment_Node(aws, "AWS Cloud — ap-southeast-1 (Singapore)", "Production VPC") {
        Deployment_Node(publicSubnet, "Public Subnet", "AWS ALB + WAF") {
            Container(apiGateway, "API Gateway", "Kong on EKS (x2 pods)", "Nhận traffic HTTPS và rate limiting.")
        }

        Deployment_Node(privateApp, "Private App Subnet", "Amazon EKS Cluster") {
            Deployment_Node(orderPod, "Kubernetes Deployment (x3 replicas)", "Docker / JDK 17") {
                Container(orderService, "Order & Menu Service", "Spring Boot", "Xử lý đơn hàng và thực đơn.")
            }
            Deployment_Node(workerPod, "Kubernetes Deployment (x2 replicas)", "Docker / Alpine Linux") {
                Container(dispatchWorker, "Dispatch Worker", "Go", "Điều phối tài xế.")
            }
        }

        Deployment_Node(privateData, "Private Data Subnet", "AWS Managed Services") {
            Deployment_Node(rds, "Amazon RDS Multi-AZ", "PostgreSQL 16 (Primary + Standby)") {
                ContainerDb(postgres, "Primary Database", "PostgreSQL", "Lưu trữ dữ liệu đơn hàng.")
            }
            Deployment_Node(elasticache, "Amazon ElastiCache", "Redis Cluster") {
                ContainerDb(redis, "Cache & Geo Store", "Redis", "Cache menu và tọa độ tài xế.")
            }
            Deployment_Node(msk, "Amazon MSK", "Managed Apache Kafka (3 brokers)") {
                ContainerQueue(kafka, "Event Bus", "Apache Kafka", "Truyền sự kiện bất đồng bộ.")
            }
        }
    }

    Rel(mobileApp, apiGateway, "Gọi API", "HTTPS / TLS 1.3")
    Rel(apiGateway, orderService, "Định tuyến nội bộ", "HTTP")
    Rel(orderService, postgres, "Đọc/ghi dữ liệu", "JDBC / SSL")
    Rel(orderService, redis, "Đọc/ghi cache", "TLS")
    Rel(orderService, kafka, "Phát sự kiện", "SASL/SSL")
    Rel(dispatchWorker, kafka, "Tiêu thụ sự kiện", "SASL/SSL")
    Rel(dispatchWorker, redis, "Truy vấn GEO", "TLS")
```

---

## 4. Tóm tắt: Khi nào dùng sơ đồ nào?

| Bạn đang muốn trả lời câu hỏi gì? | Chọn sơ đồ |
|---|---|
| Toàn bộ công ty có bao nhiêu hệ thống nối với nhau? | **System Landscape** |
| Hệ thống của mình làm gì, ai dùng, nối với bên thứ 3 nào? | **Level 1: System Context** |
| Hệ thống gồm những app/service/DB/queue nào? Dùng công nghệ gì? | **Level 2: Container** |
| Bên trong 1 service có những module/component nào? | **Level 3: Component** |
| Class/interface/pattern chi tiết của 1 component ra sao? | **Level 4: Code (Classes)** |
| Luồng nghiệp vụ X chạy theo thứ tự từng bước như thế nào? | **Dynamic Diagram** |
| Các service được chạy trên Docker/K8s/AWS/Subnet nào? | **Deployment Diagram** |
