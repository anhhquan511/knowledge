# Bài 3 (L): Liskov Substitution Principle (LSP)

> *"Objects of a superclass shall be replaceable with objects of its subclasses without breaking the application."* — Barbara Liskov
> *(Mọi đối tượng của lớp con phải có thể **thay thế hoàn toàn đối tượng của lớp cha** mà không làm chương trình hoạt động sai lệch.)*

---

## 1. Hiểu đúng bản chất LSP

Kế thừa (`extends` / `implements`) trong lập trình hướng đối tượng **không chỉ là quan hệ "IS-A" theo nghĩa tiếng Anh đời thường**, mà phải là quan hệ **"IS-SUBSTITUTABLE-FOR" (thay thế được về mặt hành vi / hợp đồng)**.

Ví dụ kinh điển:
* Trong toán học, **Hình vuông (Square) LÀ Hình chữ nhật (Rectangle)**.
* Nhưng trong lập trình với `Rectangle` có hai hàm thay đổi kích thước độc lập `setWidth(w)` và `setHeight(h)`:
  * Người dùng `Rectangle` kỳ vọng: đặt `width = 5` và `height = 4` thì diện tích **phải bằng 20** (đặt chiều rộng không làm thay đổi chiều cao).
  * Nếu `Square extends Rectangle` và override `setWidth` để sửa luôn cả `height` → khi gọi `setWidth(5); setHeight(4);`, diện tích ra `16` thay vì `20`!
  * `Square` đã **phá vỡ kỳ vọng (contract)** của `Rectangle` → **vi phạm LSP**.

### 4 quy tắc hành vi của LSP
Khi lớp con kế thừa lớp cha (hoặc implement interface):
1. **Không siết chặt điều kiện đầu vào (Preconditions)**: Lớp cha chấp nhận số dương bất kỳ thì lớp con không được tự ý cấm số > 100.
2. **Không nới lỏng cam kết đầu ra (Postconditions)**: Lớp cha cam kết trả về danh sách không `null` thì lớp con không được trả về `null`.
3. **Giữ nguyên bất biến (Invariants)** của lớp cha: Ví dụ các thuộc tính độc lập ở cha không bị liên đới phá vỡ ở con.
4. **Không ném ngoại lệ bất ngờ**: Đặc biệt là `UnsupportedOperationException` cho một method mà lớp cha hứa sẽ hoạt động bình thường.

---

## 2. Ví dụ đối chiếu (Java 17)

### BAD — `BadSquare extends BadRectangle` phá vỡ kỳ vọng của client

```java
public class BadRectangle {
    protected int width;
    protected int height;

    public void setWidth(int width) { this.width = width; }
    public void setHeight(int height) { this.height = height; }
    public int area() { return width * height; }
}

public class BadSquare extends BadRectangle {
    @Override
    public void setWidth(int width) {
        this.width = width;
        this.height = width; // Phá vỡ giả định width & height độc lập!
    }

    @Override
    public void setHeight(int height) {
        this.width = height;
        this.height = height;
    }
}
```

Khi một hàm nhận `BadRectangle`:
```java
void resizeAndVerify(BadRectangle rect) {
    rect.setWidth(5);
    rect.setHeight(4);
    // Kỳ vọng 20, nhưng nếu truyền BadSquare sẽ ra 16 -> BUG!
    assert rect.area() == 20;
}
```

### GOOD — Tách chung hành vi hợp lệ lên Abstraction (`Shape`), không ép kế thừa sai

```java
public interface Shape {
    int area();
}

public record Rectangle(int width, int height) implements Shape {
    @Override
    public int area() {
        return width * height;
    }
}

public record Square(int side) implements Shape {
    @Override
    public int area() {
        return side * side;
    }
}
```

Lúc này cả `Rectangle` và `Square` đều thay thế hoàn toàn được cho `Shape` ở bất kỳ nơi nào cần tính diện tích `area()`, không có hành vi gây bất ngờ nào.

---

## 3. Dấu hiệu vi phạm LSP hay gặp nhất trong thực tế

1. **Method rỗng hoặc ném `UnsupportedOperationException`**:
   ```java
   // BAD: Penguin là Bird ngoài đời, nhưng không bay được!
   class Penguin extends Bird {
       @Override
       public void fly() {
           throw new UnsupportedOperationException("Penguin cannot fly!");
       }
   }
   ```
2. **Phải kiểm tra `instanceof` trước khi gọi hàm của lớp cha**:
   ```java
   // BAD: Nếu đã phải check instanceof để né lỗi thì kế thừa đang sai!
   if (!(account instanceof FixedTermAccount)) {
       account.withdraw(amount);
   }
   ```
3. **Kế thừa chỉ để tái sử dụng vài dòng code**: Thay vì `extends`, hãy ưu tiên **Composition over Inheritance** (chứa đối tượng kia làm field).

---

## 4. Checklist tự review LSP

- [ ] Có lớp con nào override method rồi để trống (`// do nothing`) hoặc ném `UnsupportedOperationException` không?
- [ ] Có đoạn code nào phải dùng `if (obj instanceof SubClass)` để xử lý ngoại lệ riêng cho lớp con không?
- [ ] Thay mọi đối tượng lớp cha bằng bất kỳ lớp con nào có làm Unit Test của lớp cha bị fail không?
- [ ] Quan hệ kế thừa có đúng về **hành vi**, hay chỉ đang ghép theo nghĩa đời thường?

---

## 5. Thực hành LSP

Mở package `com.knowledge.solid.l_lsp` trong `SOLID/practice`:
1. **Ví dụ tham khảo**: So sánh `bad/BadRectangle.java` + `bad/BadSquare.java` với `good/Shape.java` + `good/Rectangle.java` + `good/Square.java`, chạy `LspExampleTest.java`.
2. **Bài tập tự làm**: Mở `exercise/BankAccount.java`, `exercise/FixedTermAccount.java`, `exercise/WithdrawalService.java` và `BankAccountLspTest.java`.
   * **Vấn đề**: `FixedTermAccount` (tài khoản tiết kiệm có kỳ hạn, không được rút tiền trước hạn) đang `extends BankAccount` nhưng lại ném `UnsupportedOperationException` ở `withdraw()`, làm vỡ `WithdrawalService`.
   * **Nhiệm vụ**: Thiết kế lại phân cấp interface/class (ví dụ tách `Account` chỉ có nạp tiền & xem số dư, và `WithdrawableAccount` cho các tài khoản được rút tiền như `CheckingAccount`) để không bao giờ có ngoại lệ bất ngờ khi thay thế kiểu.
   * **Điều kiện hoàn thành**: Cập nhật bài tập và `BankAccountLspTest.java` sao cho thiết kế tuân thủ LSP và `mvn test -Dtest=BankAccountLspTest` pass 100%.
