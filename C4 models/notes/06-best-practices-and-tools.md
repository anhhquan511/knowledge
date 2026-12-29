# Best Practices, Lỗi thường gặp & Công cụ cho C4 Model

Vẽ được một sơ đồ C4 đúng kỹ thuật mới chỉ là một nửa chặng đường — nửa còn lại là làm sao để **người khác đọc hiểu ngay trong 30 giây** và **sơ đồ không bị bỏ xó thành tài liệu chết**.

---

## 1. Quy tắc trình bày sơ đồ chuẩn C4 (Notation Checklist)

C4 Model **không bắt buộc** màu sắc hay hình dạng cụ thể, nhưng Simon Brown đề xuất **bộ checklist chất lượng bắt buộc** cho mọi sơ đồ:

1. **Tiêu đề rõ ràng (*Title*)**: Ghi rõ **loại sơ đồ** + **tên hệ thống/container** (ví dụ: `Container Diagram — Hệ thống E-Commerce ShopMini`).
2. **Đầy đủ thông tin trong mỗi hộp (*Element*)**:
   - **Tên** (Name)
   - **Loại** (Type — ví dụ `[Container: Spring Boot]`, `[Software System]`, `[Person]`)
   - **Mô tả ngắn** (1–2 dòng nói rõ *trách nhiệm*)
3. **Mũi tên có chiều và nhãn rõ ràng (*Relationships*)**:
   - Luôn dùng **mũi tên một chiều** (tránh vẽ mũi tên 2 đầu `<-->` gây mơ hồ: *ai là người chủ động gọi ai?*). Nếu cả hai bên đều chủ động gọi nhau, hãy vẽ **2 mũi tên riêng biệt** với nhãn riêng (ví dụ: `Order Service -> VNPay: Tạo giao dịch` và `VNPay -> Order Service: Gửi webhook kết quả`).
   - Ghi nhãn theo **chủ ngữ → động từ → tân ngữ**: đặt mũi tên từ A sang B với nhãn `"Đọc/ghi dữ liệu đơn hàng [JDBC]"` để đọc thành câu hoàn chỉnh: *"Order Service đọc/ghi dữ liệu đơn hàng từ Order Database qua JDBC"*.
4. **Bảng chú giải (*Legend / Key*)**: Nếu tự vẽ bằng Draw.io / Excalidraw / Miro, **luôn có Legend** giải thích màu xanh đậm = hệ thống của mình, màu xám = hệ thống bên ngoài, nét đứt = ranh giới hệ thống, hình trụ = database...
5. **Quy ước màu sắc nhất quán giữa các cấp độ**: Màu của một hệ thống ngoài (xám) ở Level 1 phải giữ nguyên màu xám ở Level 2 và Level 3.
6. **Không nhồi nhét quá nhiều phần tử**: Một sơ đồ lý tưởng có **5–15 hộp**. Nếu vượt quá 20 hộp, hãy tách thành nhiều sơ đồ theo miền nghiệp vụ (*Bounded Context*) hoặc nâng mức trừu tượng lên.

---

## 2. 7 lỗi sai kinh điển khi vẽ C4 Model

| # | Lỗi thường gặp | Cách sửa đúng |
|---|---|---|
| **1** | **Trộn lẫn nhiều cấp độ trên 1 hình** (vẽ `User`, `OrderController`, `PostgreSQL`, `Kubernetes` chung một hình) | Tách đúng tầng: `User` & `System` (L1) → `Service` & `DB` (L2) → `Controller` (L3) → `Kubernetes` (Deployment). |
| **2** | **Nhầm C4 Container với Docker Container** | C4 Container = ứng dụng/DB chạy độc lập. Docker/K8s = Deployment Node ở Deployment Diagram. |
| **3** | **Vẽ mũi tên 2 chiều `<-->` không rõ ai gọi ai** | Dùng 1 mũi tên theo chiều *khởi tạo request* (ví dụ: `App --> API: Gọi REST API`). Response là hệ quả hiển nhiên, không cần vẽ ngược lại trừ khi là callback/webhook bất đồng bộ. |
| **4** | **Bỏ trống mô tả và công nghệ** | Mỗi Container phải có `[Technology]` + 1 câu mô tả; mỗi mũi tên L2 phải có `[Protocol]`. |
| **5** | **Vẽ Level 3 & Level 4 cho mọi thứ một cách máy móc** | Luôn làm tốt L1 & L2 trước. Chỉ vẽ L3 cho service lõi phức tạp và L4 khi thật sự cần thiết (hoặc auto-generate). |
| **6** | **Mất đồng bộ giữa các cấp độ** (L2 có gọi sang Mailgun nhưng L1 quên vẽ Mailgun) | Rà soát tính nhất quán giữa L1 ↔ L2 ↔ L3 (hoặc dùng **Structurizr DSL** để sinh tự động từ 1 model duy nhất!). |
| **7** | **Vẽ xong bằng ảnh PNG rồi để trong slide/Confluence không ai cập nhật** | Áp dụng **Diagrams-as-Code** lưu ngay trong Git repository cùng với source code và review qua Pull Request. |

---

## 3. Diagrams-as-Code vs Công cụ kéo thả

### So sánh các công cụ phổ biến nhất cho C4 Model

| Công cụ | Loại | Điểm mạnh | Điểm yếu | Phù hợp khi |
|---|---|---|---|---|
| **Structurizr DSL** *(của chính Simon Brown)* | Model-as-Code (tạo 1 model, xuất nhiều view) | **Đảm bảo nhất quán 100%** giữa L1–L4, click zoom in/out tương tác, hỗ trợ export PlantUML/Mermaid | Cần học cú pháp DSL riêng, chạy qua Docker (`structurizr/lite`) hoặc web | Dự án nghiêm túc, hệ thống trung bình–lớn cần bảo trì dài hạn |
| **Mermaid** (`C4Context`, `C4Container`...) | Diagram-as-Code | **Render trực tiếp trên GitHub, GitLab, Notion, VS Code, IntelliJ** mà không cần build step | Hỗ trợ layout C4 còn hạn chế hơn PlantUML/Structurizr; mỗi diagram viết tách biệt | Tài liệu sống ngay trong `README.md`, ADR, RFC, Wiki |
| **C4-PlantUML** | Diagram-as-Code | Rất trưởng thành, đẹp, hỗ trợ đầy đủ Sprite/Icon, Legend, Tag, Deployment | Cần PlantUML renderer / plugin để xem trước | Team quen hệ sinh thái Java / IntelliJ / AsciiDoc / Confluence |
| **IcePanel** | Công cụ Web chuyên dụng cho C4 | Giao diện kéo-thả rất đẹp, có mô hình nền (*model-based*) và liên kết code | Bản miễn phí giới hạn số lượng object/model | Team cần cộng tác trực quan giữa PM, BA và Architect |
| **Draw.io (diagrams.net) / Excalidraw** | Kéo-thả tự do | Linh hoạt 100%, dễ chỉnh bố cục đẹp cho slide thuyết trình | Dễ mất đồng bộ giữa các tầng, khó diff trên Git | Vẽ nháp (*whiteboarding*), thuyết trình, phỏng vấn System Design |

### Tư duy quan trọng: "Model-as-Code" vs "Diagram-as-Code"
- Với **Mermaid / PlantUML / Draw.io**: Nếu bạn đổi tên hệ thống thanh toán từ `VNPay` thành `Payment Hub`, bạn phải sửa tay ở cả L1, L2, L3, Dynamic, Deployment.
- Với **Structurizr DSL**: Bạn chỉ định nghĩa `payment = softwareSystem "Payment Hub"` **một lần duy nhất** trong khối `model { ... }`, sau đó khai báo các `views { ... }` (Context, Container, Component, Deployment). Đổi 1 chỗ, mọi sơ đồ tự động cập nhật đồng bộ!

---

## 4. Tích hợp C4 Model vào quy trình phát triển thực tế

1. **Lưu sơ đồ trong `docs/architecture/` của Git repo** (cạnh mã nguồn và các file ADR — *Architecture Decision Records*).
2. **Bắt đầu từ nhẹ đến nặng**:
   - Tuần 1 của dự án: Chốt **Level 1 (Context)** và **Level 2 (Containers)**.
   - Khi thiết kế service cốt lõi: Bổ sung **Level 3 (Components)** và **Dynamic Diagram** cho các luồng phức tạp nhất (ví dụ thanh toán, đồng bộ kho).
   - Trước khi lên Production: Hoàn thiện **Deployment Diagram**.
3. **Cập nhật sơ đồ trong Pull Request**: Khi thêm 1 microservice mới, 1 database/Redis mới, hoặc tích hợp 1 đối tác thứ 3 mới, yêu cầu cập nhật file C4 ngay trong cùng PR đó.
