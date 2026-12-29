# Tổng quan về C4 Model

> *"Một sơ đồ kiến trúc tốt không cần phải tuân theo một chuẩn ký hiệu phức tạp, mà cần truyền đạt đúng mức độ chi tiết cho đúng đối tượng người xem mà không gây nhầm lẫn."* — Simon Brown

**C4 Model** là phương pháp tiếp cận gọn nhẹ (*lightweight*) và phân cấp (*hierarchical*) để **mô hình hóa và trực quan hóa kiến trúc phần mềm**, do **Simon Brown** sáng tạo trong giai đoạn 2006–2011 (dựa trên kinh nghiệm với UML và mô hình 4+1 View Model).

Tên gọi **C4** là viết tắt của 4 cấp độ trừu tượng hóa cốt lõi:

1. **C**ontext (*System Context* — Ngữ cảnh hệ thống)
2. **C**ontainers (Các ứng dụng / kho dữ liệu chạy độc lập)
3. **C**omponents (Các thành phần bên trong một Container)
4. **C**ode / **C**lasses (Các lớp / cấu trúc mã nguồn bên trong một Component)

> **Lưu ý về tên gọi Level 4**: Trong các tài liệu sớm hơn và nhiều sơ đồ tư duy (mindmap), Level 4 thường được ghi là **Classes**. Trong tài liệu C4 chính thức hiện nay, Simon Brown gọi rộng hơn là **Code** (vì không phải ngôn ngữ nào cũng là OOP dùng class — có thể là module, struct, function, hoặc bảng ER). Về bản chất, **Classes** là hình thức phổ biến nhất của **Code**.

---

## 1. Tại sao cần C4 Model? (Vấn đề của sơ đồ kiến trúc truyền thống)

Trong thực tế các dự án phần mềm, sơ đồ kiến trúc thường rơi vào 2 thái cực:

1. **Quá sơ sài (Boxes & Lines vô nghĩa)**: Vài hình hộp nối với nhau bằng mũi tên không có nhãn, trộn lẫn khái niệm — đặt *User*, *Spring Boot*, *Docker*, *OrderController* và *MySQL* ngang hàng trên cùng một hình. Không ai hiểu thực sự hệ thống chạy thế nào.
2. **Quá nặng nề (UML hàn lâm)**: Cố dùng đầy đủ chuẩn UML phức tạp, tốn nhiều thời gian vẽ nhưng chỉ một số ít người hiểu ký hiệu, và sơ đồ nhanh chóng lỗi thời (*out-of-date*) ngay khi code thay đổi.

**C4 Model giải quyết vấn đề này bằng 3 nguyên lý:**
- **Phân cấp mức độ trừu tượng (*Abstractions first*)**: Định nghĩa rõ 4 khái niệm cốt lõi (Person, Software System, Container, Component) trước khi bàn đến hình vẽ.
- **Tách biệt góc nhìn theo đối tượng (*Audience-oriented*)**: Không cố nhồi tất cả thông tin vào một bức tranh duy nhất.
- **Độc lập ký hiệu (*Notation-independent*)**: C4 không ép bạn dùng hình tròn hay hình vuông cụ thể — điều bắt buộc là **tiêu đề rõ ràng, mô tả ngắn, công nghệ sử dụng, nhãn trên mũi tên và bảng chú giải (Legend)**.

---

## 2. Ẩn dụ kinh điển: "Google Maps cho mã nguồn"

Cách dễ nhất để hiểu C4 Model là tưởng tượng bạn đang sử dụng **Google Maps**:

```text
Level 1: System Context   ──► Bản đồ cả quốc gia / khu vực  (Thấy vị trí hệ thống giữa các hệ thống khác)
   │  [Zoom in vào Hệ thống của bạn]
   ▼
Level 2: Containers       ──► Bản đồ thành phố              (Thấy các ứng dụng, API, Database, Queue)
   │  [Zoom in vào 1 Container cụ thể]
   ▼
Level 3: Components       ──► Bản đồ quận / tuyến phố       (Thấy các module/service bên trong ứng dụng)
   │  [Zoom in vào 1 Component cụ thể]
   ▼
Level 4: Code (Classes)   ──► Bản đồ từng ngôi nhà / căn phòng (Thấy class, interface, method, schema)
```

Mỗi lần **zoom in** xuống một mức sâu hơn, bạn thu hẹp phạm vi (*scope*) lại nhưng tăng độ chi tiết kỹ thuật lên.

---

## 3. Mô hình trừu tượng hóa tĩnh (Static Structure)

C4 Model mô tả hệ thống phần mềm theo cấu trúc lồng nhau rất tự nhiên:

```text
Software System (Hệ thống phần mềm)
 └── chứa 1 hoặc nhiều Containers (Web App, Mobile App, Backend API, Database, Message Broker...)
      └── mỗi Container chứa nhiều Components (Controller, Service, Repository, Validator...)
           └── mỗi Component được cài đặt bởi các Code elements (Classes, Interfaces, Objects, Functions...)
```

| Khái niệm | Định nghĩa ngắn gọn | Ví dụ thực tế |
|---|---|---|
| **Person** | Con người (actor/role) tương tác với hệ thống | Khách hàng, Quản trị viên, Nhân viên CSKH |
| **Software System** | Cấp trừu tượng cao nhất mang lại giá trị nghiệp vụ cho người dùng | Hệ thống E-Commerce, Hệ thống Internet Banking, Cổng thanh toán VNPay |
| **Container** | Một đơn vị **chạy/triển khai độc lập** (ứng dụng hoặc nơi lưu trữ dữ liệu) | React SPA, Spring Boot API, PostgreSQL DB, Redis Cache, Kafka |
| **Component** | Một nhóm chức năng liên quan được đóng gói sau một ranh giới/interface rõ ràng **bên trong 1 Container** | `OrderController`, `PaymentService`, `InventoryFacade`, `JwtAuthFilter` |
| **Code (Classes)** | Các thành phần cấp ngôn ngữ lập trình tạo nên Component | `OrderServiceImpl.java`, `OrderRepository.java`, `Order.java` |

---

## 4. Bảng so sánh tổng quan 4 cấp độ

| Tiêu chí | Level 1: Context | Level 2: Containers | Level 3: Components | Level 4: Code (Classes) |
|---|---|---|---|---|
| **Phạm vi** | 1 Software System + xung quanh | Bên trong 1 Software System | Bên trong 1 Container | Bên trong 1 Component |
| **Thành phần chính** | Person, Software System | Container, Person, External System | Component, Container khác | Class, Interface, Entity |
| **Mức độ chi tiết kỹ thuật** | Không (hoặc rất ít) | Trung bình (Tech stack, giao thức) | Khá cao (Design, package, module) | Rất cao (Code thực tế) |
| **Đối tượng xem** | Cả Technical & Non-Technical | Architect, Dev, DevOps, Tester | Architect, Developer | Developer |
| **Bắt buộc nên có?** | **Có (luôn luôn)** | **Có (hầu hết mọi dự án)** | **Tùy chọn** (cho container quan trọng) | **Hiếm khi vẽ tay** (nên auto-generate từ IDE) |
| **Tốc độ lỗi thời** | Rất chậm (vài tháng – vài năm) | Chậm (khi thêm/bớt service/DB) | Trung bình (khi refactor module) | Rất nhanh (mỗi ngày/tuần) |

---

## 5. Các sơ đồ bổ trợ (Supplementary Diagrams)

Ngoài 4 sơ đồ cấu trúc tĩnh ở trên, C4 Model còn có 3 sơ đồ bổ trợ dùng khi cần diễn giải góc nhìn khác:
1. **System Landscape Diagram**: Mức cao hơn cả Level 1 — vẽ toàn cảnh *nhiều* hệ thống phần mềm trong cùng một doanh nghiệp/tổ chức.
2. **Dynamic Diagram**: Thể hiện **trình tự tương tác theo thời gian** cho một kịch bản/use-case cụ thể (giống Sequence/Communication diagram nhưng ở mức Container hoặc Component).
3. **Deployment Diagram**: Ánh xạ các **Container** lên **hạ tầng triển khai thực tế** (AWS/GCP, Kubernetes, Docker, VM, Load Balancer, CDN...).

---

## 6. So sánh C4 Model và UML

Nhiều người nhầm tưởng C4 Model là "đối thủ thay thế hoàn toàn UML". Thực tế **C4 bổ sung và đơn giản hóa UML**:

| Tiêu chí | C4 Model | UML (Unified Modeling Language) |
|---|---|---|
| **Mục tiêu** | Trực quan hóa kiến trúc nhanh, dễ hiểu cho mọi vai trò | Chuẩn hóa mô hình hóa phần mềm toàn diện (14 loại sơ đồ) |
| **Độ khó học** | Rất thấp (15–30 phút nắm được nguyên lý) | Cao (nhiều ký hiệu, mũi tên, stereotype chặt chẽ) |
| **Cấp độ mạnh nhất** | Level 1 (Context) & Level 2 (Containers) & Level 3 (Components) | Level 4 (Class Diagram, Sequence Diagram, State Machine) |
| **Cách kết hợp tốt nhất** | Dùng C4 cho Level 1–3 + Deployment | Dùng UML Class Diagram / Sequence Diagram ở Level 4 hoặc khi phân tích luồng phức tạp |

---

## 7. Khi nào nên áp dụng C4 Model?

- **Khởi tạo dự án mới (System Design / RFC / ADR)**: Dùng Level 1 & Level 2 để cả team và stakeholder chốt kiến trúc trước khi code.
- **Onboarding thành viên mới**: Một dev mới vào dự án chỉ cần xem Level 1 → Level 2 → Level 3 là hiểu bản đồ toàn bộ hệ thống trong 30 phút thay vì mò mẫm hàng trăm file code.
- **Review kiến trúc / Audit bảo mật / Phân tích hiệu năng**: Nhìn ngay được ranh giới mạng (*trust boundaries*), luồng dữ liệu, single point of failure.
- **Thuyết trình cho cả sếp/BA lẫn kỹ sư**: Đưa Level 1 cho sếp/BA, đưa Level 2–3 cho kỹ sư — cả hai đều nói về cùng một sự thật (*Single Source of Truth*).
