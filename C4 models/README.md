# C4 Model — Mô hình hóa Kiến trúc Phần mềm

Kho ghi chú lý thuyết chi tiết, quy tắc thực hành tốt (*best practices*) và các ví dụ thực tế đầy đủ 4 cấp độ cho **C4 Model** — bộ công cụ trực quan hóa kiến trúc phần mềm của **Simon Brown**.

> *"C4 Model giống như Google Maps cho mã nguồn của bạn: cho phép zoom từ bức tranh toàn cảnh hệ thống xuống tận từng class/code tùy theo đối tượng người nghe."*

## Cấu trúc thư mục

```text
C4 models/
├── README.md                                  # Tổng quan, mục lục & hướng dẫn xem sơ đồ
├── notes/                                     # Ghi chú lý thuyết chi tiết
│   ├── 00-c4-overview.md                      # Tổng quan C4 Model, ẩn dụ Google Maps & so sánh UML
│   ├── 01-level1-context.md                   # Level 1: System Context Diagram
│   ├── 02-level2-containers.md                # Level 2: Container Diagram (C4 Container ≠ Docker)
│   ├── 03-level3-components.md                # Level 3: Component Diagram
│   ├── 04-level4-code-classes.md              # Level 4: Code / Classes Diagram
│   ├── 05-supplementary-diagrams.md           # Sơ đồ bổ trợ: Landscape, Dynamic, Deployment
│   └── 06-best-practices-and-tools.md         # Quy tắc trình bày, lỗi thường gặp & Diagrams-as-Code
└── examples/                                  # Ví dụ thực tế hoàn chỉnh từ Level 1 -> Level 4
    ├── 01-ecommerce-system/                   # Case Study 1: Hệ thống E-Commerce (ShopMini)
    │   ├── README.md                          # Đầy đủ 4 levels + Dynamic + Deployment (Mermaid)
    │   ├── workspace.dsl                      # Mã nguồn Structurizr DSL hoàn chỉnh
    │   └── c4-plantuml.puml                   # Mã nguồn C4-PlantUML hoàn chỉnh
    └── 02-internet-banking-system/            # Case Study 2: Internet Banking (ví dụ kinh điển)
        └── README.md                          # Phân tích đầy đủ 4 levels của Big Bank plc
```

## Lộ trình đọc

- [ ] **Bài 0**: [Tổng quan về C4 Model](./notes/00-c4-overview.md) — Tại sao cần C4, mô hình trừu tượng 4 cấp độ và sự khác biệt với UML
- [ ] **Bài 1 (Level 1)**: [System Context Diagram](./notes/01-level1-context.md) — Bức tranh toàn cảnh: người dùng & các hệ thống bên ngoài
- [ ] **Bài 2 (Level 2)**: [Container Diagram](./notes/02-level2-containers.md) — Kiến trúc cấp ứng dụng, dịch vụ, database & phân biệt với Docker Container
- [ ] **Bài 3 (Level 3)**: [Component Diagram](./notes/03-level3-components.md) — Cấu trúc các module/thành phần bên trong một Container
- [ ] **Bài 4 (Level 4)**: [Code / Classes Diagram](./notes/04-level4-code-classes.md) — Chi tiết cấp lớp/mã nguồn & khi nào KHÔNG nên vẽ tay
- [ ] **Bài 5**: [Các sơ đồ bổ trợ (Supplementary Diagrams)](./notes/05-supplementary-diagrams.md) — System Landscape, Dynamic Diagram & Deployment Diagram
- [ ] **Bài 6**: [Best Practices & Công cụ Diagrams-as-Code](./notes/06-best-practices-and-tools.md) — Nguyên tắc trình bày rõ ràng, checklist rà soát và lựa chọn tool
- [ ] **Thực hành — Case Study 1**: [Hệ thống E-Commerce (ShopMini)](./examples/01-ecommerce-system/README.md) — Kèm file [Structurizr DSL](./examples/01-ecommerce-system/workspace.dsl) và [C4-PlantUML](./examples/01-ecommerce-system/c4-plantuml.puml)
- [ ] **Thực hành — Case Study 2**: [Hệ thống Internet Banking](./examples/02-internet-banking-system/README.md) — Ví dụ kinh điển của Simon Brown

## Tóm tắt nhanh 4 chữ C

| Level | Tên gọi | Câu hỏi trả lời | Đối tượng người xem chính |
|---|---|---|---|
| **C1** | **Context** (System Context) | Hệ thống nằm ở đâu trong thế giới thực? Ai dùng nó? Nó giao tiếp với hệ thống ngoài nào? | Mọi người (Khách hàng, PM, BA, Dev, Ops) |
| **C2** | **Containers** | Hệ thống gồm những ứng dụng / dịch vụ / kho dữ liệu nào chạy độc lập? Chúng nói chuyện bằng giao thức gì? | Technical people (Architect, Dev, DevOps, QA) |
| **C3** | **Components** | Bên trong một Container có những khối chức năng (module/component) nào và trách nhiệm ra sao? | Software Architect, Developer |
| **C4** | **Code (Classes)** | Một Component quan trọng được cài đặt thành các class/interface/bảng dữ liệu nào? | Developer (nên tự động sinh từ IDE/code) |

## Cách xem sơ đồ trong kho này

1. **GitHub / VS Code / IntelliJ IDEA**: Các file `.md` sử dụng cú pháp **Mermaid** (`C4Context`, `C4Container`, `C4Component`, `C4Dynamic`, `C4Deployment`, `classDiagram`) nên có thể xem trực tiếp trong Markdown Preview (cài plugin Mermaid nếu IDE chưa bật sẵn).
2. **Structurizr DSL**: Mở file [workspace.dsl](./examples/01-ecommerce-system/workspace.dsl) và dán vào [Structurizr Playground](https://structurizr.com/dsl) hoặc chạy cục bộ bằng Docker (`structurizr/lite`) để xem toàn bộ 4 cấp độ có thể click zoom-in/zoom-out.
3. **PlantUML**: Mở file [c4-plantuml.puml](./examples/01-ecommerce-system/c4-plantuml.puml) bằng plugin PlantUML trong IntelliJ IDEA / VS Code hoặc dán lên PlantUML Server.
