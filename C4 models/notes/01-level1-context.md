# Level 1: System Context Diagram (Ngữ cảnh Hệ thống)

> **Mục tiêu**: Lùi lại một bước để nhìn **bức tranh toàn cảnh** — hệ thống của bạn là một "hộp đen" (*black box*) ở trung tâm, bao quanh bởi **những người dùng (Users/Personas)** và **các hệ thống phần mềm bên ngoài (External Systems)** mà nó tương tác.

---

## 1. Bản chất & Câu hỏi cần trả lời

Ở Level 1, chúng ta **cố tình bỏ qua chi tiết công nghệ bên trong** (không quan tâm dùng Java hay Go, PostgreSQL hay MongoDB, REST hay gRPC). Thay vào đó, sơ đồ trả lời 3 câu hỏi cốt lõi:

1. **Hệ thống đang xây dựng là gì** và mang lại giá trị nghiệp vụ gì?
2. **Ai sử dụng hệ thống này?** (Các nhóm người dùng / vai trò / persona khác nhau).
3. **Hệ thống phụ thuộc vào (hoặc cung cấp dữ liệu cho) những hệ thống ngoài nào?**

---

## 2. Các thành phần xuất hiện ở Level 1

| Thành phần | Ký hiệu / Vai trò | Ví dụ |
|---|---|---|
| **Person (Người dùng)** | Các vai trò người dùng thực tế tương tác với hệ thống | Khách mua hàng, Nhân viên kho, Quản trị viên hệ thống |
| **Software System (Hệ thống trung tâm)** | Chính hệ thống bạn đang thiết kế/tài liệu hóa (nổi bật nhất, thường tô màu đậm) | Hệ thống Đặt đồ ăn Online |
| **External Software System (Hệ thống bên ngoài)** | Các hệ thống thuộc bên thứ 3 hoặc thuộc đội/phòng ban khác mà bạn **không sở hữu code** (thường tô màu xám) | Cổng thanh toán VNPay, Dịch vụ gửi SMS/Email, Google Maps API, Hệ thống Kế toán ERP |
| **Relationships (Mũi tên tương tác)** | Luồng tương tác nghiệp vụ giữa Person ↔ System và System ↔ System | "Đặt món và theo dõi đơn hàng", "Gửi yêu cầu thanh toán", "Gửi thông báo qua email" |

---

## 3. Đối tượng người xem & Lợi ích

- **Đối tượng**: **Tất cả mọi người** — từ CEO, Product Manager, Business Analyst, khách hàng đến Developer và DevOps.
- **Lợi ích**:
  - Giúp team kỹ thuật và team nghiệp vụ nói cùng một ngôn ngữ ngay ngày đầu dự án.
  - Xác định rõ **phạm vi dự án (Scope)**: cái nào mình tự xây (*in-scope*), cái nào tích hợp bên ngoài (*external dependency*).
  - Phát hiện sớm các rủi ro tích hợp (ví dụ: phụ thuộc vào 1 hệ thống legacy hoặc API bên thứ 3 có SLA thấp).

---

## 4. Ví dụ minh họa (Hệ thống Đặt đồ ăn Online)

```mermaid
C4Context
    title System Context Diagram — Hệ thống Đặt đồ ăn Online (FoodFast)

    Person(customer, "Khách hàng", "Người dùng tìm quán, đặt món và theo dõi giao hàng.")
    Person(merchant, "Chủ nhà hàng", "Quản lý thực đơn, nhận và chuẩn bị đơn hàng.")
    Person(driver, "Tài xế giao hàng", "Nhận cuốc giao đồ ăn và cập nhật vị trí.")

    System(foodfast, "Hệ thống FoodFast", "Cho phép khách hàng đặt đồ ăn trực tuyến và điều phối tài xế giao hàng.")

    System_Ext(payment, "Cổng thanh toán (VNPay/Momo)", "Xử lý thanh toán thẻ, ví điện tử và hoàn tiền.")
    System_Ext(maps, "Google Maps Platform", "Cung cấp bản đồ, tính khoảng cách và dẫn đường.")
    System_Ext(notification, "Dịch vụ Thông báo (FCM / SMS)", "Gửi push notification và tin nhắn OTP.")

    Rel(customer, foodfast, "Tìm món, đặt hàng, đánh giá")
    Rel(merchant, foodfast, "Quản lý menu, xác nhận đơn")
    Rel(driver, foodfast, "Nhận đơn và cập nhật lộ trình")

    Rel(foodfast, payment, "Gửi yêu cầu thanh toán & nhận webhook kết quả")
    Rel(foodfast, maps, "Tính quãng đường, thời gian giao dự kiến")
    Rel(foodfast, notification, "Gửi OTP và thông báo trạng thái đơn")
```

---

## 5. Những sai lầm thường gặp ở Level 1

1. **Đưa chi tiết nội bộ vào Context Diagram**:
   - *Sai*: Vẽ riêng `Web App`, `Mobile App`, `PostgreSQL`, `Redis` ở Level 1.
   - *Đúng*: Gom toàn bộ chúng thành **1 hộp duy nhất** là `Hệ thống FoodFast`. Chi tiết bên trong dành cho Level 2.
2. **Đặt tên mối quan hệ quá chung chung**:
   - *Sai*: Mũi tên chỉ ghi `"Uses"` hoặc `"Calls API"`.
   - *Đúng*: Ghi rõ mục đích nghiệp vụ như `"Gửi yêu cầu thanh toán thẻ"`, `"Lấy tọa độ và ước tính thời gian giao"`.
3. **Vẽ quá nhiều hệ thống ngoài không liên quan trực tiếp**:
   - Chỉ vẽ các hệ thống có tương tác **trực tiếp** với hệ thống của bạn. (Nếu muốn vẽ cả bức tranh 20 hệ thống trong công ty, hãy dùng **System Landscape Diagram**).
4. **Nhầm lẫn giữa Person và External System**:
   - Nếu một hệ thống tự động gọi vào hệ thống của bạn (ví dụ cron job từ hệ thống kế toán), nó là `External System`, không phải `Person`.

---

## 6. Checklist tự kiểm tra Level 1

- [ ] Có đúng **1 hệ thống trung tâm** nổi bật không?
- [ ] Người không biết lập trình (PM/BA/khách hàng) nhìn vào 30 giây có hiểu ngay hệ thống làm gì không?
- [ ] Đã loại bỏ hoàn toàn tên database, framework, message broker nội bộ khỏi hình chưa?
- [ ] Mọi mũi tên đều có **chiều rõ ràng** và **nhãn mô tả ý nghĩa nghiệp vụ** chưa?
