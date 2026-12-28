# Bài 4 (I): Interface Segregation Principle (ISP)

> *"Clients should not be forced to depend upon interfaces that they do not use."* — Robert C. Martin
> *(Không nên ép một client phải phụ thuộc vào những interface / method **mà nó không hề sử dụng**.)*

---

## 1. Hiểu đúng bản chất ISP

Thay vì tạo một **Interface khổng lồ ("Fat Interface")** chứa tất cả mọi tính năng có thể nghĩ ra, hãy tách thành nhiều **Interface nhỏ gọn, tập trung vào từng vai trò cụ thể (*Role Interfaces*)**.

Khi một interface quá lớn, hai hậu quả xảy ra đồng thời:
1. **Phía triển khai (Implementor)** bị ép phải viết code cho những hàm không liên quan → thường đành để trống hoặc ném `UnsupportedOperationException` (vô tình kéo theo vi phạm **LSP**!).
2. **Phía sử dụng (Client)** bị phụ thuộc thừa vào những method nó không gọi → mỗi khi một method không liên quan trên interface bị sửa chữ ký (*signature*), client vẫn bị ảnh hưởng và phải biên dịch lại.

---

## 2. Ví dụ đối chiếu (Java 17)

### BAD — Fat Interface bắt máy in cũ phải có cả `scan` và `fax`

```java
public interface BadMultiFunctionDevice {
    String print(String document);
    String scan(String document);
    String fax(String document);
}

public class BadBasicPrinter implements BadMultiFunctionDevice {
    @Override
    public String print(String document) {
        return "Printing: " + document;
    }

    @Override
    public String scan(String document) {
        throw new UnsupportedOperationException("Basic printer cannot scan");
    }

    @Override
    public String fax(String document) {
        throw new UnsupportedOperationException("Basic printer cannot fax");
    }
}
```

### GOOD — Tách thành các Role Interface nhỏ gọn

```java
public interface Printer {
    String print(String document);
}

public interface Scanner {
    String scan(String document);
}

public interface FaxMachine {
    String fax(String document);
}

// Máy in cơ bản chỉ implement đúng khả năng nó có
public class BasicPrinter implements Printer {
    @Override
    public String print(String document) {
        return "Printing: " + document;
    }
}

// Máy văn phòng đa năng implement nhiều interface một lúc (Java hỗ trợ đa kế thừa interface!)
public class OfficeAllInOneMachine implements Printer, Scanner, FaxMachine {
    @Override
    public String print(String document) {
        return "Office printing: " + document;
    }

    @Override
    public String scan(String document) {
        return "Office scanning: " + document;
    }

    @Override
    public String fax(String document) {
        return "Office faxing: " + document;
    }
}
```

Và service chỉ cần in tài liệu sẽ chỉ nhận `Printer`:
```java
public class DocumentPrintService {
    public String printReport(Printer printer, String content) {
        return printer.print(content);
    }
}
```

---

## 3. Mối quan hệ giữa ISP, SRP và LSP

* **SRP** nhìn từ góc độ **class**: một class nên có một trách nhiệm / một lý do để thay đổi.
* **ISP** nhìn từ góc độ **client & interface**: tách interface sao cho mỗi nhóm client chỉ nhìn thấy đúng những hàm nó cần.
* Vi phạm **ISP** rất thường dẫn tới vi phạm **LSP**, vì lớp implement buộc phải ném `UnsupportedOperationException` ở các hàm thừa.

---

## 4. Ví dụ ISP ngay trong Java chuẩn & Spring

* Java Collection tách rõ `Iterable` (chỉ duyệt), `Collection` (tập hợp), `List` (có thứ tự/index), `Set` (không trùng), `Queue` (hàng đợi).
* Trong kiến trúc CQRS / Clean Architecture: tách `OrderReadRepository` (chỉ có `findById`, `findAll`) và `OrderWriteRepository` (`save`, `delete`) để màn hình báo cáo không thể vô tình gọi `delete()`.

---

## 5. Checklist tự review ISP

- [ ] Có interface nào có quá nhiều method phục vụ nhiều nhóm client khác nhau không?
- [ ] Có class implement interface nào phải để thân hàm rỗng, `return null`, hoặc ném `UnsupportedOperationException` không?
- [ ] Một client chỉ cần đọc dữ liệu có đang bị buộc phụ thuộc vào interface chứa cả hàm ghi/xóa không?
- [ ] Tên interface có phản ánh đúng **vai trò / năng lực** (`Printable`, `Auditable`, `ReadableRepository`) không?

---

## 6. Thực hành ISP

Mở package `com.knowledge.solid.i_isp` trong `SOLID/practice`:
1. **Ví dụ tham khảo**: So sánh `bad/BadMultiFunctionDevice.java` + `bad/BadBasicPrinter.java` với các interface nhỏ trong `good/`, chạy `IspExampleTest.java`.
2. **Bài tập tự làm**: Mở `exercise/Worker.java`, `exercise/HumanWorker.java`, `exercise/RobotWorker.java`, `exercise/FactoryShiftManager.java` và `WorkerIspTest.java`.
   * **Vấn đề**: Interface `Worker` bắt cả `RobotWorker` phải cài đặt `eat()` và `takeBreak()`, khiến `RobotWorker` phải ném `UnsupportedOperationException`.
   * **Nhiệm vụ**: Tách `Worker` thành các interface nhỏ hơn (ví dụ `Workable`, `Feedable`, `Restable`) và cập nhật `FactoryShiftManager` để phân tách luồng làm việc với luồng nghỉ/ăn trưa cho nhóm nhân sự phù hợp.
   * **Điều kiện hoàn thành**: Refactor bài tập & cập nhật `WorkerIspTest.java`, chạy `mvn test -Dtest=WorkerIspTest` pass 100%.
