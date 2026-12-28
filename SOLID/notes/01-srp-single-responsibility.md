# Bài 1 (S): Single Responsibility Principle (SRP)

> *"A module should be responsible to one, and only one, actor."* — Robert C. Martin (*Clean Architecture*)
> *(Một class/module chỉ nên có **một lý do duy nhất để thay đổi**.)*

---

## 1. Hiểu đúng bản chất SRP

Nhiều người mới học hiểu nhầm SRP là *"mỗi class chỉ làm 1 việc, hay chỉ có 1 hàm"*. **Cách hiểu đó chưa chính xác!**

Bản chất thật sự của SRP gắn với **người yêu cầu thay đổi (Actor / Stakeholder)**:
* Giả sử class `InvoiceManager` vừa:
  1. Tính tổng tiền hóa đơn + thuế VAT (do **bộ phận Kế toán / Kinh doanh** quyết định luật).
  2. Lưu hóa đơn xuống Database (do **team Hạ tầng / DBA** quyết định schema & công nghệ lưu trữ).
  3. Định dạng và in/xuất hóa đơn ra text/PDF (do **bộ phận Vận hành / CSKH** quyết định mẫu in).
* Khi team Kế toán đổi công thức tính thuế, ta phải sửa `InvoiceManager` → vô tình có nguy cơ làm hỏng phần lưu DB hoặc mẫu in hóa đơn.
* Class đó có **3 lý do khác nhau để thay đổi** → **vi phạm SRP**.

> **Mẹo nhận diện nhanh**: Hãy thử mô tả vai trò của class trong 1 câu ngắn. Nếu câu đó có từ **"và" (and)**, **"hoặc" (or)** nối nhiều mảng nghiệp vụ khác nhau (ví dụ: *"tính lương **và** lưu vào database **và** xuất file CSV"*), rất có thể class đang vi phạm SRP.

---

## 2. Ví dụ đối chiếu (Java 17)

### BAD — Ôm đồm nhiều trách nhiệm trong một class

```java
public class BadInvoiceManager {
    private final List<String> savedRecords = new ArrayList<>();

    // Lý do thay đổi 1: Luật tính tiền & thuế (Kế toán)
    public double calculateTotal(Invoice invoice) {
        double subtotal = invoice.items().stream()
                .mapToDouble(item -> item.unitPrice() * item.quantity())
                .sum();
        return subtotal * (1 + invoice.taxRate());
    }

    // Lý do thay đổi 2: Mẫu hiển thị/in ấn (CSKH)
    public String formatReceipt(Invoice invoice) {
        double total = calculateTotal(invoice);
        return "INVOICE #" + invoice.id() + " | Total: " + total;
    }

    // Lý do thay đổi 3: Cách lưu trữ dữ liệu (Hạ tầng/DB)
    public void saveToDatabase(Invoice invoice) {
        savedRecords.add(invoice.id() + ":" + calculateTotal(invoice));
    }
}
```

**Hậu quả**:
* Đổi định dạng hóa đơn → phải đụng vào file chứa logic tính thuế.
* Muốn tái sử dụng logic tính tổng tiền ở màn hình báo giá (không lưu DB) → vẫn phải kéo theo cả phần lưu trữ và in ấn.
* Class ngày càng phình to thành **God Class**.

### GOOD — Tách mỗi trách nhiệm thành một class có độ gắn kết cao (*High Cohesion*)

```java
// 1. Chỉ chịu trách nhiệm tính toán tiền hóa đơn
public class InvoiceCalculator {
    public double calculateTotal(Invoice invoice) {
        double subtotal = invoice.items().stream()
                .mapToDouble(item -> item.unitPrice() * item.quantity())
                .sum();
        return subtotal * (1 + invoice.taxRate());
    }
}

// 2. Chỉ chịu trách nhiệm định dạng hiển thị hóa đơn
public class InvoiceFormatter {
    public String format(Invoice invoice, double total) {
        return "INVOICE #%s | Customer: %s | Total: %.2f"
                .formatted(invoice.id(), invoice.customerName(), total);
    }
}

// 3. Chỉ chịu trách nhiệm lưu trữ dữ liệu
public class InMemoryInvoiceRepository {
    private final Map<String, Invoice> storage = new LinkedHashMap<>();

    public void save(Invoice invoice) {
        storage.put(invoice.id(), invoice);
    }
}

// 4. Điều phối luồng xử lý (Orchestrator / Application Service)
public class InvoiceService {
    private final InvoiceCalculator calculator;
    private final InvoiceFormatter formatter;
    private final InMemoryInvoiceRepository repository;
    // ...
}
```

**Lợi ích**:
* Thay đổi mẫu in chỉ sửa `InvoiceFormatter`, không đụng `InvoiceCalculator`.
* Viết Unit Test cho công thức tính thuế cực nhanh và sạch, không cần khởi tạo DB hay printer.
* Mỗi class ngắn gọn, dễ đọc, tên gọi thể hiện rõ vai trò.

---

## 3. Hiểu lầm thường gặp

| Hiểu lầm | Thực tế đúng |
|---|---|
| *"SRP nghĩa là mỗi class chỉ được có 1 method."* | Sai. Một class `InvoiceCalculator` hoàn toàn có thể có `calculateSubtotal()`, `calculateTax()`, `calculateTotal()` — tất cả cùng phục vụ **một trách nhiệm tính toán**. |
| *"Tách càng nhiều class càng tốt."* | Sai. Tách quá nhỏ những thứ luôn thay đổi cùng nhau sẽ tạo ra *Shotgun Surgery* (mỗi lần sửa 1 tính năng phải mở 10 file). |
| *"Class điều phối (`InvoiceService`) làm nhiều bước nên vi phạm SRP?"* | Không. Trách nhiệm duy nhất của `InvoiceService` là **điều phối (orchestration)** quy trình nghiệp vụ, không tự chứa chi tiết tính thuế hay SQL. |

---

## 4. Checklist tự review SRP

- [ ] Class có thể mô tả rõ mục đích trong **một câu ngắn không có chữ "và"** nối hai mảng khác nhau không?
- [ ] Logic nghiệp vụ (tính toán, validate) đã tách khỏi tầng hạ tầng (DB, file, HTTP, gửi email) chưa?
- [ ] Logic định dạng hiển thị (HTML, CSV, JSON, Console) đã tách khỏi logic tính toán chưa?
- [ ] Các field trong class có được hầu hết các method sử dụng chung không? (Nếu nửa trên class chỉ dùng field A/B, nửa dưới chỉ dùng field C/D → dấu hiệu rõ ràng cần tách đôi!)

---

## 5. Thực hành SRP

Mở package `com.knowledge.solid.s_srp` trong `SOLID/practice`:
1. **Ví dụ tham khảo**: So sánh `bad/BadInvoiceManager.java` và nhóm class trong `good/` (`InvoiceCalculator`, `InvoiceFormatter`, `InMemoryInvoiceRepository`, `InvoiceService`), chạy `SrpExampleTest.java`.
2. **Bài tập tự làm**: Mở `exercise/EmployeeReportManager.java` và `EmployeeReportManagerTest.java`.
   * **Nhiệm vụ**: Tách `EmployeeReportManager` đang ôm 3 trách nhiệm (tính lương thực nhận, lưu lịch sử bảng lương, xuất báo cáo CSV) thành các class riêng biệt rõ ràng, cùng 1 service điều phối.
   * **Điều kiện hoàn thành**: Chạy `mvn test -Dtest=EmployeeReportManagerTest` pass 100%.
