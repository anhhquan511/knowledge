# Bài 1: Meaningful Names (Đặt tên có nghĩa)

> *"Tên của một biến, hàm hay lớp cần trả lời được mọi câu hỏi lớn: tại sao nó tồn tại, nó làm gì và được dùng như thế nào. Nếu tên cần comment đi kèm để giải thích, thì tên đó chưa thể hiện rõ ý định."* — Robert C. Martin (*Clean Code*)

Trong thực tế, tỷ lệ thời gian **đọc code** so với **viết code** thường vượt quá **10:1**. Đặt tên tốt là bước đầu tiên, rẻ nhất nhưng mang lại hiệu quả rõ rệt nhất để làm code dễ đọc và dễ bảo trì.

---

## 1. Thể hiện rõ ý định (Use Intention-Revealing Names)

Đừng dùng các tên mơ hồ buộc người đọc phải lần ngược lại logic hoặc đọc comment mới hiểu.

```java
// BAD
int d; // elapsed time in days

// GOOD
int elapsedTimeInDays;
int daysSinceCreation;
```

```java
// BAD: Không rõ mảng theList chứa gì, số 4 nghĩa là gì, hàm trả về gì
public List<int[]> getThem(List<int[]> theList) {
    List<int[]> list1 = new ArrayList<>();
    for (int[] x : theList) {
        if (x[0] == 4) {
            list1.add(x);
        }
    }
    return list1;
}

// GOOD: Chỉ cần đọc tên là hiểu ngay bài toán (ví dụ game dò mìn Minesweeper)
public List<Cell> getFlaggedCells(List<Cell> gameBoard) {
    List<Cell> flaggedCells = new ArrayList<>();
    for (Cell cell : gameBoard) {
        if (cell.isFlagged()) {
            flaggedCells.add(cell);
        }
    }
    return flaggedCells;
}
```

---

## 2. Tránh gây hiểu nhầm (Avoid Disinformation)

* Không đặt tên có chứa kiểu dữ liệu sai sự thật: nếu dùng `Set<Account>`, **đừng** đặt là `accountList` → hãy đặt `accounts` hoặc `accountGroup`.
* Tránh các chữ cái dễ nhầm lẫn như `l` (chữ L thường dễ nhầm số `1`) và `O` (chữ O hoa dễ nhầm số `0`).
* Tránh các tên gần giống nhau nhưng khác rất ít ở cuối (khó phân biệt nhanh khi đọc và dễ chọn nhầm khi IDE auto-complete).

---

## 3. Phân biệt có ý nghĩa (Make Meaningful Distinctions)

Đừng thêm số hoặc từ đệm vô nghĩa chỉ để trình biên dịch không báo lỗi trùng tên.

```java
// BAD: a1, a2 không cho biết đâu là nguồn, đâu là đích
public void copyChars(char[] a1, char[] a2) { ... }

// GOOD
public void copyChars(char[] source, char[] destination) { ... }
```

Tránh các "từ nhiễu" (*noise words*) không thêm thông tin gì:
* `ProductInfo` vs `ProductData` → khác gì `Product`?
* `CustomerObject`, `nameString`, `theAmount` → thừa `Object`, `String`, `the`.

---

## 4. Dễ phát âm và dễ tìm kiếm (Pronounceable & Searchable Names)

* **Dễ phát âm**: Khi trao đổi với đồng đội, bạn sẽ không muốn đọc `"genymdhms"` (generation year month day hour minute second). Hãy viết `generationTimestamp`.
* **Dễ tìm kiếm (Tránh Magic Numbers)**: Những con số trơ trọi như `7`, `0.1`, `86400`, `4` rất khó tìm bằng Ctrl+F và khó hiểu ý nghĩa. Hãy đặt thành hằng số `static final`.

```java
// BAD: 5, 4, 34 là gì?
for (int j = 0; j < 34; j++) {
    s += (t[j] * 4) / 5;
}

// GOOD
private static final int WORK_DAYS_PER_WEEK = 5;
private static final int REAL_DAYS_PER_IDEAL_DAY = 4;

int totalRealTaskDays = 0;
for (int taskEstimate : taskEstimates) {
    int realTaskDays = taskEstimate * REAL_DAYS_PER_IDEAL_DAY;
    int realTaskWeeks = realTaskDays / WORK_DAYS_PER_WEEK;
    totalRealTaskDays += realTaskWeeks;
}
```

---

## 5. Quy tắc ngữ pháp cho Class, Method, Boolean

| Thành phần | Quy tắc | Ví dụ tốt | Ví dụ nên tránh |
|---|---|---|---|
| **Class / Record / Enum** | Danh từ / Cụm danh từ | `Customer`, `OrderCalculator`, `AccountParser` | `ManageCustomer`, `ProcessData`, `Util`, `Manager` (quá chung chung) |
| **Method** | Động từ / Cụm động từ | `calculateTotal()`, `deletePage()`, `saveOrder()` | `total()`, `page()`, `orderData()` |
| **Boolean (biến & hàm)** | Tiền tố câu hỏi `is`, `has`, `can`, `should` | `isActive`, `hasDiscount()`, `canCheckout()` | `activeFlag`, `discount()`, `checkStatus()` |

---

## 6. Một từ cho một khái niệm (Pick One Word per Concept)

Trong cùng một dự án, hãy thống nhất một thuật ngữ cho một hành động giống nhau:
* Đừng lớp này viết `fetchUser()`, lớp kia viết `retrieveOrder()`, lớp nọ lại `getProduct()` nếu cả ba đều làm chung một việc là truy vấn dữ liệu.
* Ngược lại, **đừng dùng 1 từ cho 2 mục đích khác nhau** (ví dụ `add()` ở nơi này là cộng hai số/nối chuỗi, ở nơi khác lại là chèn phần tử vào danh sách — khi đó nên dùng `insert()` hoặc `append()` cho trường hợp sau).

---

## 7. Tránh bắt người đọc "dịch" trong đầu (Avoid Mental Mapping)

Người đọc không nên phải tự nhớ "à `r` là url đã bỏ host, `c` là khách hàng, `t` là tổng tiền".
* Biến 1 chữ cái (`i`, `j`, `k`) chỉ nên dùng trong vòng lặp `for` truyền thống có phạm vi rất nhỏ.
* Trong các phạm vi lớn hơn, **độ dài tên nên tỷ lệ thuận với phạm vi (scope) của nó**: biến cục bộ trong 3 dòng có thể ngắn, nhưng field của class hay hằng số toàn cục phải thật rõ ràng.

---

## 8. Thêm ngữ cảnh hợp lý (và tránh ngữ cảnh thừa)

* **Thiếu ngữ cảnh**: Nếu bạn thấy biến `state` đứng lẻ loi, khó biết là trạng thái đơn hàng hay tên bang trong địa chỉ → gom các biến liên quan (`street`, `city`, `state`, `zipCode`) vào class/record `Address`.
* **Thừa ngữ cảnh**: Đã ở bên trong class `Order` rồi thì không cần đặt tên field là `orderId`, `orderItems`, `orderTotal` → chỉ cần `id`, `items`, `total`.

---

## 9. Quy ước chuẩn trong Java (Java Naming Conventions)

* **Package**: toàn bộ chữ thường, không gạch dưới (`com.knowledge.cleancode.ch01_naming` — dùng chữ thường nối liền trong dự án thực tế).
* **Class / Interface / Record / Enum**: `PascalCase` (`OrderService`, `DiscountPolicy`).
* **Method / Biến / Field**: `camelCase` (`calculateTotalPrice`, `customerType`).
* **Hằng số (`static final`)**: `UPPER_SNAKE_CASE` (`VIP_DISCOUNT_RATE`, `MAX_RETRY_COUNT`).

---

## Checklist tự review khi đặt tên

- [ ] Đọc tên biến/hàm lên mà **không cần đọc phần thân code hay comment** có đoán được ý nghĩa không?
- [ ] Còn **magic number** hay **magic string** nào chưa được đặt thành hằng số hoặc `enum` không?
- [ ] Có từ viết tắt khó hiểu (`cust`, `amt`, `flg`, `prc`, `lst`) nào không?
- [ ] Tên hàm có bắt đầu bằng **động từ**, tên class là **danh từ**, boolean dùng `is/has/can` không?
- [ ] Trong cùng file/module, các khái niệm giống nhau đã dùng **cùng một từ vựng** chưa?

---

## Thực hành Bài 1

Mở thư mục `CleanCode/practice/src/main/java/com/knowledge/cleancode/ch01_naming/`:
1. **Ví dụ tham khảo**: So sánh `bad/BadBoardScanner.java` và `good/FlaggedCellFinder.java`.
2. **Bài tập tự làm**: Mở `exercise/OrderProc.java` và test tương ứng `OrderProcTest.java`.
   * Nhiệm vụ: Refactor tên biến, tên hằng số, tên hàm, tham số và kiểu trạng thái trong `OrderProc.java` cho sạch (có thể giữ nguyên public API hoặc cập nhật luôn cả `OrderProcTest.java` sao cho rõ nghĩa hơn).
   * Điều kiện hoàn thành: Chạy `OrderProcTest` (hoặc `mvn test`) **pass 100%**!
