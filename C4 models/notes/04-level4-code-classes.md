# Level 4: Code / Classes Diagram (Sơ đồ Mã nguồn / Lớp)

> **Mục tiêu**: **Zoom in** vào bên trong **một Component cụ thể** để nhìn thấy cách nó được cài đặt ở mức mã nguồn — thông thường bằng **UML Class Diagram**, **Entity-Relationship (ER) Diagram**, hoặc sơ đồ cấu trúc module/interface.

---

## 1. "Classes" hay "Code"?

- Trong các tài liệu đời đầu và nhiều mindmap học kiến trúc (như nhánh `C4 models -> Context, Containers, Components, Classes`), Level 4 được gọi là **Classes**.
- Trong chuẩn C4 hiện tại, Simon Brown đổi tên thành **Code** để bao quát cả các ngôn ngữ không thuần hướng đối tượng (như Go dùng `struct`/`interface`, Rust dùng `trait`/`module`, TypeScript/Functional dùng `module`/`function`, hoặc thiết kế dữ liệu dùng **ER Diagram**).
- Với Java / C# / TypeScript OOP, **UML Class Diagram** chính là hình thức chuẩn và phổ biến nhất của Level 4.

---

## 2. Nguyên tắc vàng của Level 4: "Đừng vẽ tay cho mọi thứ!"

Simon Brown đưa ra lời khuyên rất thực tế về Level 4:

> **Không khuyến nghị vẽ tay Level 4 cho toàn bộ hệ thống**, trừ những **Component thực sự phức tạp hoặc cốt lõi** (ví dụ: áp dụng Design Pattern quan trọng, State Machine phức tạp, lõi tính giá/thuật toán, hoặc cấu trúc Domain Model trọng yếu).

**Lý do:**
1. Code thay đổi hằng ngày → sơ đồ vẽ tay ở mức class sẽ **lỗi thời gần như ngay lập tức**.
2. Chính **IDE của bạn** (IntelliJ IDEA Ultimate Diagrams, Visual Studio Class Designer, PlantUML generator, Mermaid CLI) có thể **tự động sinh (auto-generate)** sơ đồ class trực tiếp từ mã nguồn thực tế bất cứ lúc nào cần.

### Khi nào NÊN tạo Level 4?
- Khi đang **thiết kế giải pháp kỹ thuật (RFC / Design Doc)** cho một phần lõi phức tạp *trước khi viết code* (ví dụ: thiết kế Strategy + Factory cho tích hợp nhiều cổng thanh toán).
- Khi cần **giải thích một Design Pattern** hoặc **Domain Model / Database Schema** cho đồng đội.
- Khi tài liệu hóa **Public SDK / Library API** mà team khác sẽ gọi vào.

---

## 3. Ví dụ minh họa (Zoom in vào `Payment Gateway Facade`)

Giả sử chúng ta zoom vào Component **`Payment Gateway Facade`** từ Level 3 của hệ thống **FoodFast**. Component này đóng gói việc thanh toán qua nhiều nhà cung cấp (VNPay, Momo) bằng **Facade + Strategy Pattern**:

```mermaid
classDiagram
    direction TB

    class PaymentGatewayFacade {
        -Map~PaymentMethod, PaymentProvider~ providers
        -PaymentTransactionRepository txRepo
        +initiatePayment(Order order, PaymentMethod method) PaymentUrlResult
        +handleWebhook(PaymentMethod method, WebhookPayload payload) PaymentStatus
    }

    class PaymentProvider {
        <<interface>>
        +supports() PaymentMethod
        +createPaymentUrl(PaymentRequest request) PaymentUrlResult
        +verifySignature(WebhookPayload payload) boolean
        +parseCallback(WebhookPayload payload) PaymentResult
    }

    class VnPayProvider {
        -VnPayConfig config
        -HmacSigner signer
        +supports() PaymentMethod
        +createPaymentUrl(PaymentRequest request) PaymentUrlResult
        +verifySignature(WebhookPayload payload) boolean
        +parseCallback(WebhookPayload payload) PaymentResult
    }

    class MomoProvider {
        -MomoConfig config
        -HmacSigner signer
        +supports() PaymentMethod
        +createPaymentUrl(PaymentRequest request) PaymentUrlResult
        +verifySignature(WebhookPayload payload) boolean
        +parseCallback(WebhookPayload payload) PaymentResult
    }

    class HmacSigner {
        +sign(String data, String secretKey) String
        +verify(String data, String signature, String secretKey) boolean
    }

    class PaymentMethod {
        <<enumeration>>
        VNPAY
        MOMO
        CASH_ON_DELIVERY
    }

    class PaymentTransaction {
        -UUID id
        -UUID orderId
        -BigDecimal amount
        -PaymentMethod method
        -PaymentStatus status
        -String externalTxRef
        -Instant createdAt
        +markSucceeded(String externalTxRef) void
        +markFailed(String reason) void
    }

    PaymentGatewayFacade --> PaymentProvider : delegates to
    PaymentGatewayFacade ..> PaymentMethod : routes by
    PaymentGatewayFacade --> PaymentTransaction : creates & updates
    VnPayProvider ..|> PaymentProvider : implements
    MomoProvider ..|> PaymentProvider : implements
    VnPayProvider --> HmacSigner : uses
    MomoProvider --> HmacSigner : uses
```

---

## 4. Liên kết giữa Level 4 với SOLID & Design Patterns

Nếu bạn đã xem qua các thư mục `SOLID/` và `DesignPatterns/` trong kho kiến thức này, bạn sẽ thấy sự gắn kết rất rõ:
- **Level 1–2 (Architecture)**: Quan tâm đến ranh giới hệ thống, giao thức mạng, tính sẵn sàng, khả năng mở rộng (*scalability*), tách biệt dịch vụ.
- **Level 3 (Component Design)**: Quan tâm đến *Modularization*, *Cohesion* (gắn kết cao), *Coupling* (phụ thuộc lỏng), *Clean/Hexagonal Architecture*.
- **Level 4 (Code / Classes)**: Là nơi **SOLID Principles** (SRP, OCP, LSP, ISP, DIP) và **Design Patterns** (Strategy, Factory, Facade, Adapter, Observer...) thể hiện trực tiếp trên từng class và interface!

---

## 5. Mẹo trình bày Level 4 gọn gàng

- **Ẩn bớt nhiễu (*noise*)**: Không cần liệt kê getter/setter, `toString()`, `equals()`, `hashCode()`, hay các thư viện logger/annotation trong sơ đồ thiết kế.
- **Tập trung vào hành vi & quan hệ**: Làm nổi bật Interface (`<<interface>>`), quan hệ kế thừa/triển khai (`..|>`), phụ thuộc (`-->`), và các method cốt lõi tạo nên hợp đồng (*contract*).
- **Tự động hóa khi có thể**: Trong IntelliJ IDEA, chuột phải vào một package → **Diagrams → Show Diagram** để xem sơ đồ Level 4 luôn luôn đúng 100% với code hiện tại.
