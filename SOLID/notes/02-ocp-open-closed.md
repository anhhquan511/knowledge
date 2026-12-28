# Bài 2 (O): Open/Closed Principle (OCP)

> *"Software entities (classes, modules, functions, etc.) should be open for extension, but closed for modification."* — Bertrand Meyer / Robert C. Martin
> *(Các thực thể phần mềm nên **mở để mở rộng**, nhưng **đóng để sửa đổi**.)*

---

## 1. Hiểu đúng bản chất OCP

* **Open for extension (Mở để mở rộng)**: Khi có yêu cầu nghiệp vụ mới (ví dụ thêm loại mã giảm giá mới, thêm đơn vị vận chuyển mới, thêm cổng thanh toán mới), ta có thể bổ sung hành vi mới bằng cách **viết thêm class mới**.
* **Closed for modification (Đóng để sửa đổi)**: Ta **không phải sửa đi sửa lại** code lõi đã được test kỹ và đang chạy ổn định trên production.

Tại sao điều này quan trọng?
* Mỗi lần sửa code cũ đang chạy tốt là một lần **tăng rủi ro regression bug** (làm hỏng tính năng cũ).
* Nếu chuỗi `if-else` / `switch` theo `type` nằm rải rác ở 4–5 chỗ, khi thêm loại mới bạn rất dễ bỏ sót một chỗ.

---

## 2. Ví dụ đối chiếu (Java 17)

### BAD — Hard-code nhánh `if-else` / `switch` theo từng loại giảm giá

```java
public class BadDiscountCalculator {

    public double calculateDiscount(String customerType, double orderAmount) {
        if ("REGULAR".equals(customerType)) {
            return 0;
        } else if ("MEMBER".equals(customerType)) {
            return orderAmount * 0.05;
        } else if ("VIP".equals(customerType)) {
            return orderAmount * 0.15;
        } else if ("BLACK_FRIDAY".equals(customerType)) {
            return Math.min(orderAmount * 0.30, 500_000);
        }
        throw new IllegalArgumentException("Unknown discount type: " + customerType);
    }
}
```

**Vấn đề**: Mỗi mùa khuyến mãi mới (`TET_HOLIDAY`, `NEW_USER`, `STUDENT`), ta đều phải mở `BadDiscountCalculator`, chỉnh sửa thêm `else if`, biên dịch và test lại toàn bộ class cũ.

### GOOD — Tách phần biến đổi ra sau một Abstraction (Strategy Pattern)

```java
// Abstraction ổn định — đóng để sửa đổi
public interface DiscountPolicy {
    double calculateDiscount(double orderAmount);
}

// Các chiến lược cụ thể — mở để mở rộng
public class NoDiscountPolicy implements DiscountPolicy {
    @Override
    public double calculateDiscount(double orderAmount) {
        return 0;
    }
}

public class PercentageDiscountPolicy implements DiscountPolicy {
    private final double rate;

    public PercentageDiscountPolicy(double rate) {
        this.rate = rate;
    }

    @Override
    public double calculateDiscount(double orderAmount) {
        return orderAmount * rate;
    }
}

public class CappedPercentageDiscountPolicy implements DiscountPolicy {
    private final double rate;
    private final double maxDiscount;

    public CappedPercentageDiscountPolicy(double rate, double maxDiscount) {
        this.rate = rate;
        this.maxDiscount = maxDiscount;
    }

    @Override
    public double calculateDiscount(double orderAmount) {
        return Math.min(orderAmount * rate, maxDiscount);
    }
}

// Class sử dụng chỉ biết đến interface DiscountPolicy
public class OrderPricingService {
    public double calculateFinalPrice(double orderAmount, DiscountPolicy discountPolicy) {
        double discount = discountPolicy.calculateDiscount(orderAmount);
        return Math.max(0, orderAmount - discount);
    }
}
```

Khi công ty ra chương trình mới (ví dụ *Mua trên 1 triệu giảm thẳng 200k*), bạn chỉ cần **tạo thêm class `FixedThresholdDiscountPolicy implements DiscountPolicy`** — `OrderPricingService` không cần sửa lấy một dòng!

---

## 3. Các kỹ thuật phổ biến để đạt OCP trong Java

1. **Polymorphism / Strategy Pattern**: Dùng `interface` (như ví dụ trên) và truyền implementation từ ngoài vào.
2. **Map/Registry lookup**: Lưu `Map<String, Strategy>` hoặc tiêm danh sách `List<Strategy>` (rất phổ biến trong Spring Boot) thay vì `switch-case` cứng.
3. **Template Method / Decorator Pattern**: Mở rộng hành vi bằng cách bọc (*wrap*) thêm lớp mới (ví dụ bọc thêm logging, caching, retry quanh một service mà không sửa service gốc).

---

## 4. Lưu ý thực tế (Tránh hiểu cứng nhắc)

* **"Đóng để sửa đổi" không có nghĩa là cấm sửa bug!** Nếu phát hiện bug trong công thức cũ, dĩ nhiên phải sửa trực tiếp ở class đó.
* Không thể đóng 100% trước mọi thay đổi tương lai. Hãy chỉ trừu tượng hóa ở **những trục thay đổi thực sự có khả năng mở rộng** (loại thanh toán, loại giảm giá, loại xuất file, loại thông báo...).
* Nếu dùng Java 17 `sealed interface` + `switch` pattern matching cho một tập dữ liệu **cố định hiếm khi thêm loại mới** (ví dụ `Result = Success | Failure`), đó là đánh đổi có chủ đích — không phải lúc nào `switch` cũng là xấu.

---

## 5. Checklist tự review OCP

- [ ] Có chuỗi `if-else` / `switch` kiểm tra `type`, `enum`, hoặc `instanceof` lặp đi lặp lại khi thêm nghiệp vụ mới không?
- [ ] Nếu ngày mai thêm một loại mới (ví dụ thêm đơn vị giao hàng mới), mình có thể làm bằng cách **tạo class mới** mà không sửa logic lõi không?
- [ ] Việc trừu tượng hóa có xuất phát từ nhu cầu mở rộng thật sự, hay chỉ là thêm interface vô ích?

---

## 6. Thực hành OCP

Mở package `com.knowledge.solid.o_ocp` trong `SOLID/practice`:
1. **Ví dụ tham khảo**: So sánh `bad/BadDiscountCalculator.java` và nhóm class trong `good/`, chạy `OcpExampleTest.java`.
2. **Bài tập tự làm**: Mở `exercise/ShippingFeeCalculator.java` và `ShippingFeeCalculatorTest.java`.
   * **Nhiệm vụ**: Refactor chuỗi `if-else` theo loại giao hàng (`STANDARD`, `EXPRESS`, `SAME_DAY`) sang kiến trúc mở rộng được bằng `ShippingStrategy` (ví dụ thêm loại `INTERNATIONAL` mà không cần sửa `ShippingFeeCalculator`).
   * **Điều kiện hoàn thành**: Chạy `mvn test -Dtest=ShippingFeeCalculatorTest` pass 100% và viết thêm test chứng minh mở rộng được phương thức vận chuyển mới.
