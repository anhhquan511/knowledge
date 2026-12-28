# Clean Code với Java 17

Nơi tổng hợp kiến thức và bài tập thực hành viết code sạch theo tư tưởng **Clean Code** (Robert C. Martin) kết hợp với **Java 17**.

## Cấu trúc thư mục

```text
CleanCode/
├── README.md        # Lộ trình và theo dõi tiến độ
├── notes/           # Ghi chú lý thuyết theo từng bài
└── practice/        # Maven project (JDK 17 + JUnit 5)
    ├── pom.xml
    └── src/
        ├── main/java/com/knowledge/cleancode/
        └── test/java/com/knowledge/cleancode/
```

## Lộ trình học tập

- [ ] **Bài 1**: [Meaningful Names — Đặt tên có nghĩa](./notes/01-meaningful-names.md)
- [ ] **Bài 2**: Functions — Viết hàm sạch
- [ ] **Bài 3**: Comments & Formatting — Ghi chú và định dạng code
- [ ] **Bài 4**: Error Handling & Null Safety — Xử lý lỗi và tránh `null`
- [ ] **Bài 5**: Objects, Data Structures & Classes
- [ ] **Bài 6**: SOLID Principles trong Java
- [ ] **Bài 7**: Unit Testing & Refactoring

## Cách mở và chạy trong IntelliJ IDEA

1. Nhấp chuột phải vào file `CleanCode/practice/pom.xml` → chọn **Add as Maven Project** (hoặc **Reload Maven Project**).
2. Đảm bảo Project SDK trong IntelliJ (`File → Project Structure → Project`) đang chọn **JDK 17** (hoặc mới hơn).
3. Chạy test bằng nút **Run** cạnh class Test trong IntelliJ, hoặc chạy bằng terminal tại `CleanCode/practice`:
   ```bash
   mvn test
   ```
