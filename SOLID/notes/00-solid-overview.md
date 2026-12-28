# Tổng quan về SOLID Principles

> *"Mục tiêu của thiết kế phần mềm là giảm thiểu công sức cần thiết để xây dựng và bảo trì hệ thống theo yêu cầu."* — Robert C. Martin (*Clean Architecture*)

**SOLID** là từ viết tắt của 5 nguyên tắc thiết kế hướng đối tượng (OOP) kinh điển do **Robert C. Martin (Uncle Bob)** hệ thống hóa (và tên viết tắt do Michael Feathers đặt). Chúng giúp mã nguồn dễ đọc, dễ bảo trì, dễ mở rộng và dễ viết Unit Test.

---

## 1. Bảng tóm tắt 5 nguyên tắc SOLID

| Chữ cái | Tên nguyên tắc | Bản chất ngắn gọn | Dấu hiệu vi phạm phổ biến |
|---|---|---|---|
| **S** | **Single Responsibility Principle** (Trách nhiệm đơn lẻ) | Một class/module chỉ nên có **một lý do để thay đổi** (phục vụ một actor/nhóm nghiệp vụ). | God Class ôm đồm tính toán + lưu DB + gửi email + format báo cáo. |
| **O** | **Open/Closed Principle** (Đóng/Mở) | **Mở để mở rộng**, **đóng để sửa đổi** code đã ổn định. | Chuỗi `if-else` hoặc `switch` dài theo `type` phải sửa mỗi khi thêm tính năng mới. |
| **L** | **Liskov Substitution Principle** (Thay thế Liskov) | Lớp con phải **thay thế được lớp cha** ở mọi nơi mà không làm sai lệch hành vi mong đợi. | Lớp con override method rồi ném `UnsupportedOperationException`, hoặc phá vỡ bất biến (*invariant*) của lớp cha. |
| **I** | **Interface Segregation Principle** (Phân tách Interface) | Không ép client phụ thuộc vào những method **mà nó không dùng**. | Interface "mập" (*fat interface*) chứa 10+ method, lớp implement phải để trống hoặc ném lỗi ở nhiều hàm. |
| **D** | **Dependency Inversion Principle** (Đảo ngược phụ thuộc) | Module cấp cao không phụ thuộc trực tiếp module cấp thấp; cả hai phụ thuộc **abstraction**. | Service tự `new MySqlRepository()` hay `new SmtpEmailSender()` bên trong, không thể mock khi test. |

---

## 2. Tại sao phải học SOLID? (4 "căn bệnh" của code xấu)

Khi thiết kế bỏ qua SOLID, hệ thống thường rơi vào 4 triệu chứng kinh điển:
1. **Rigidity (Cứng nhắc)**: Sửa một chỗ nhỏ phải kéo theo sửa hàng chục class khác.
2. **Fragility (Mong manh)**: Sửa tính năng A nhưng tính năng B không liên quan lại vỡ.
3. **Immobility (Khó tái sử dụng)**: Muốn lấy một đoạn logic ra dùng lại ở module khác nhưng nó dính chặt vào DB, HTTP, hoặc framework.
4. **Untestability (Khó viết Unit Test)**: Không thể chạy test nhanh trong RAM vì class gọi thẳng database thật hoặc API bên ngoài.

---

## 3. Mối liên hệ giữa 5 nguyên tắc

SOLID không phải 5 luật rời rạc mà **hỗ trợ lẫn nhau thành một vòng tròn khép kín**:

```text
SRP (Tách đúng trách nhiệm)
  └── giúp dễ tạo các Interface nhỏ gọn theo đúng vai trò (ISP)
        └── để module cấp cao chỉ phụ thuộc vào Interface đó (DIP)
              └── từ đó dễ cắm thêm implementation mới mà không sửa code cũ (OCP)
                    └── miễn là mọi implementation mới tuân thủ đúng hợp đồng hành vi (LSP)
```

---

## 4. Cảnh báo quan trọng: Tránh Over-Engineering!

SOLID là **kim chỉ nam (guidelines)**, không phải giáo điều cứng nhắc:
* **Đừng tạo Interface cho mọi class theo thói quen** (ví dụ `UserService` + `UserServiceImpl` khi bạn biết chắc chỉ có duy nhất 1 implementation và không có trục thay đổi nào — nguyên tắc YAGNI: *You Aren't Gonna Need It*).
* **Đừng tách quá vụn** đến mức mỗi hàm 2 dòng thành 1 class làm người đọc phải nhảy qua 15 file mới hiểu luồng xử lý.
* **Áp dụng đúng thời điểm**: Hãy áp dụng SOLID ngay ở các **ranh giới thay đổi rõ ràng** (cổng thanh toán, kênh thông báo, chính sách tính giá, lớp truy cập dữ liệu/bên thứ 3), hoặc khi thấy yêu cầu thực tế bắt đầu lặp lại lần thứ 2–3 (*Rule of Three*).

---

## 5. Thứ tự đọc khuyến nghị

1. [Bài 1: Single Responsibility Principle (SRP)](./01-srp-single-responsibility.md)
2. [Bài 2: Open/Closed Principle (OCP)](./02-ocp-open-closed.md)
3. [Bài 3: Liskov Substitution Principle (LSP)](./03-lsp-liskov-substitution.md)
4. [Bài 4: Interface Segregation Principle (ISP)](./04-isp-interface-segregation.md)
5. [Bài 5: Dependency Inversion Principle (DIP)](./05-dip-dependency-inversion.md)
