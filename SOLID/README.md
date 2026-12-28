# SOLID Principles với Java 17

Nơi tổng hợp kiến thức, ví dụ đối chiếu (**Bad vs Good**) và bài tập thực hành refactoring cho **5 nguyên tắc thiết kế hướng đối tượng SOLID** (Robert C. Martin) sử dụng **Java 17 + JUnit 5**.

## Cấu trúc thư mục

```text
SOLID/
├── README.md                                  # Tổng quan, lộ trình và hướng dẫn chạy
├── notes/                                     # Ghi chú lý thuyết chi tiết từng nguyên tắc
│   ├── 00-solid-overview.md                   # Tổng quan & bức tranh toàn cảnh SOLID
│   ├── 01-srp-single-responsibility.md        # S — Single Responsibility Principle
│   ├── 02-ocp-open-closed.md                  # O — Open/Closed Principle
│   ├── 03-lsp-liskov-substitution.md          # L — Liskov Substitution Principle
│   ├── 04-isp-interface-segregation.md        # I — Interface Segregation Principle
│   └── 05-dip-dependency-inversion.md         # D — Dependency Inversion Principle
└── practice/                                  # Maven project (JDK 17 + JUnit 5)
    ├── pom.xml
    └── src/
        ├── main/java/com/knowledge/solid/
        │   ├── s_srp/{bad,good,exercise}
        │   ├── o_ocp/{bad,good,exercise}
        │   ├── l_lsp/{bad,good,exercise}
        │   ├── i_isp/{bad,good,exercise}
        │   ├── d_dip/{bad,good,exercise}
        │   └── capstone/exercise              # Bài tập tổng hợp cả 5 nguyên tắc
        └── test/java/com/knowledge/solid/
```

## Lộ trình học tập

- [ ] **Bài 0**: [Tổng quan về SOLID](./notes/00-solid-overview.md) — Tại sao cần SOLID, mối liên hệ giữa 5 nguyên tắc & cảnh báo over-engineering
- [ ] **Bài 1 (S)**: [Single Responsibility Principle](./notes/01-srp-single-responsibility.md) — Một class chỉ nên có một lý do để thay đổi
- [ ] **Bài 2 (O)**: [Open/Closed Principle](./notes/02-ocp-open-closed.md) — Mở rộng dễ dàng, hạn chế sửa đổi code cũ
- [ ] **Bài 3 (L)**: [Liskov Substitution Principle](./notes/03-lsp-liskov-substitution.md) — Lớp con phải thay thế được lớp cha mà không phá vỡ hợp đồng hành vi
- [ ] **Bài 4 (I)**: [Interface Segregation Principle](./notes/04-isp-interface-segregation.md) — Chia nhỏ interface, không ép client phụ thuộc thứ không dùng
- [ ] **Bài 5 (D)**: [Dependency Inversion Principle](./notes/05-dip-dependency-inversion.md) — Phụ thuộc vào abstraction, không phụ thuộc chi tiết cụ thể
- [ ] **Bài tập tổng hợp (Capstone)**: Refactor `NotificationOrderProcessor` (chứa đủ 5 lỗi S-O-L-I-D)

## Cách học hiệu quả với kho này

1. **Đọc lý thuyết** trong `notes/` để nắm bản chất, dấu hiệu vi phạm (*code smells*) và hiểu lầm thường gặp.
2. **So sánh `bad/` vs `good/`** trong `practice/src/main/java/com/knowledge/solid/...` và chạy test ví dụ để thấy sự khác biệt về độ dễ mở rộng và khả năng test.
3. **Tự tay refactor `exercise/`**:
   - Đọc kỹ Javadoc mô tả bài toán và các yêu cầu trong file bài tập.
   - Chạy test có sẵn trước để đảm bảo mọi thứ đang xanh.
   - Refactor từng bước nhỏ, giữ (hoặc cập nhật tương ứng) Unit Test cho xanh 100%.

## Cách mở và chạy trong IntelliJ IDEA / Terminal

1. Nhấp chuột phải vào file `SOLID/practice/pom.xml` → chọn **Add as Maven Project** (hoặc **Reload Maven Project**).
2. Đảm bảo Project SDK trong IntelliJ là **JDK 17** (hoặc mới hơn).
3. Chạy toàn bộ test bằng terminal tại `SOLID/practice`:
   ```bash
   mvn test
   ```
   Hoặc chạy riêng một bài tập, ví dụ:
   ```bash
   mvn test -Dtest=EmployeeReportManagerTest
   ```
   > **Lưu ý trên Windows**: Nếu terminal mặc định đang trỏ `JAVA_HOME` sang JDK 8, hãy trỏ tạm sang JDK 17 trước khi chạy trong PowerShell:
   > ```powershell
   > $env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
   > mvn test
   > ```
