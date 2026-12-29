# Case Study 2: Hệ thống Internet Banking (Ví dụ kinh điển của Simon Brown)

Đây là ví dụ mẫu chính thức nổi tiếng nhất từ tài liệu gốc `c4model.com` của tác giả **Simon Brown** (ngân hàng giả định *Big Bank plc*), được diễn giải chi tiết bằng tiếng Việt để bạn thấy cách **zoom dần từ Level 1 xuống Level 4** mà vẫn giữ tính nhất quán tuyệt đối.

---

## Tổng quan bài toán

Ngân hàng **Big Bank plc** đã có sẵn **Hệ thống Core Banking (Mainframe)** và **Hệ thống Email** hoạt động từ nhiều năm trước. Nay ngân hàng xây dựng **Internet Banking System** để khách hàng cá nhân có thể:
- Xem số dư và lịch sử giao dịch tài khoản ngân hàng.
- Thực hiện chuyển khoản thanh toán trực tuyến trên Web hoặc Mobile App.

---

## Level 1: System Context Diagram

Ở mức cao nhất, chỉ có **1 người dùng**, **1 hệ thống trung tâm** và **2 hệ thống bên ngoài** đã tồn tại sẵn:

```mermaid
C4Context
    title Level 1: System Context Diagram — Internet Banking System (Big Bank plc)

    Person(customer, "Personal Banking Customer", "Khách hàng cá nhân có tài khoản ngân hàng tại Big Bank plc.")

    System(internetBanking, "Internet Banking System", "Cho phép khách hàng xem thông tin tài khoản ngân hàng và thực hiện thanh toán.")

    System_Ext(mainframe, "Mainframe Banking System", "Lưu trữ toàn bộ thông tin lõi về khách hàng, tài khoản và giao dịch.")
    System_Ext(email, "E-mail System", "Hệ thống Microsoft Exchange nội bộ để gửi email.")

    Rel(customer, internetBanking, "Xem số dư tài khoản và thực hiện thanh toán")
    Rel(internetBanking, mainframe, "Lấy thông tin tài khoản và thực hiện giao dịch")
    Rel(internetBanking, email, "Gửi email thông báo cho khách hàng")
    Rel(email, customer, "Gửi email tới hộp thư khách hàng")
```

**Bài học từ Level 1:**
- Dù bên trong `Internet Banking System` có cả Web, SPA, Mobile, API và Database, tất cả được gói gọn vào **1 hộp duy nhất**.
- Mọi thành viên từ Giám đốc ngân hàng đến lập trình viên đều hiểu ngay ranh giới hệ thống.

---

## Level 2: Container Diagram

Zoom vào bên trong `Internet Banking System`:

```mermaid
C4Container
    title Level 2: Container Diagram — Internet Banking System

    Person(customer, "Personal Banking Customer", "Khách hàng cá nhân.")

    System_Boundary(internetBanking, "Internet Banking System") {
        Container(webApp, "Web Application", "Java / Spring MVC", "Phân phát nội dung tĩnh và Single Page Application tới trình duyệt khách hàng.")
        Container(spa, "Single-Page Application", "JavaScript / Angular", "Cung cấp toàn bộ chức năng ngân hàng trực tuyến trên trình duyệt khách hàng.")
        Container(mobileApp, "Mobile App", "Flutter / Native iOS & Android", "Cung cấp tập chức năng ngân hàng cốt lõi trên điện thoại.")
        Container(apiApp, "API Application", "Java / Spring MVC", "Cung cấp chức năng Internet Banking qua JSON/HTTPS API.")
        ContainerDb(database, "Database", "Oracle / PostgreSQL", "Lưu trữ thông tin đăng nhập, mật khẩu đã băm, log truy cập...")
    }

    System_Ext(mainframe, "Mainframe Banking System", "Hệ thống lõi lưu tài khoản và giao dịch.")
    System_Ext(email, "E-mail System", "Hệ thống Microsoft Exchange.")

    Rel(customer, webApp, "Truy cập bigbank.com", "HTTPS")
    Rel(customer, spa, "Xem tài khoản & chuyển tiền", "Trình duyệt")
    Rel(customer, mobileApp, "Xem tài khoản & chuyển tiền", "Điện thoại")

    Rel(webApp, spa, "Tải về trình duyệt người dùng", "HTTPS")
    Rel(spa, apiApp, "Gọi API", "JSON / HTTPS")
    Rel(mobileApp, apiApp, "Gọi API", "JSON / HTTPS")

    Rel(apiApp, database, "Đọc/ghi thông tin người dùng & log", "JDBC")
    Rel(apiApp, mainframe, "Gọi nghiệp vụ ngân hàng lõi", "XML / HTTPS")
    Rel(apiApp, email, "Gửi email thông báo", "SMTP")
    Rel(email, customer, "Gửi email tới khách hàng", "Email")
```

**Bài học rất tinh tế từ Level 2 của Simon Brown:**
- Tại sao tách riêng **`Web Application`** (server trả file JS/HTML) và **`Single-Page Application`** (chạy trên trình duyệt của người dùng)?
  - Bởi vì chúng là **2 môi trường thực thi hoàn toàn khác nhau**: `Web Application` chạy trên server của ngân hàng, còn `SPA` chạy trong trình duyệt của khách hàng và giao tiếp trực tiếp qua mạng tới `API Application`!
- Kiến trúc tổng thể ở đây là **Monolithic API** (1 Container `API Application`) — rất gọn gàng, chứng minh C4 Model dùng tốt cho **cả Monolith lẫn Microservices**.

---

## Level 3: Component Diagram

Zoom vào bên trong Container **`API Application`** (Java / Spring MVC):

```mermaid
C4Component
    title Level 3: Component Diagram — API Application

    Container(spa, "Single-Page Application", "JavaScript / Angular", "Giao diện Web trên trình duyệt.")
    Container(mobileApp, "Mobile App", "iOS / Android", "Ứng dụng di động.")
    ContainerDb(database, "Database", "Oracle / PostgreSQL", "Lưu thông tin đăng nhập & access log.")
    System_Ext(mainframe, "Mainframe Banking System", "Hệ thống lõi ngân hàng.")
    System_Ext(email, "E-mail System", "Hệ thống gửi email.")

    Container_Boundary(apiApp, "API Application (Java / Spring MVC)") {
        Component(signInCtrl, "Sign In Controller", "Spring MVC REST Controller", "Cho phép người dùng đăng nhập vào Internet Banking.")
        Component(resetPwdCtrl, "Reset Password Controller", "Spring MVC REST Controller", "Cho phép đặt lại mật khẩu qua link dùng 1 lần.")
        Component(accountsCtrl, "Accounts Summary Controller", "Spring MVC REST Controller", "Trả về danh sách tóm tắt các tài khoản ngân hàng của khách hàng.")

        Component(securityComp, "Security Component", "Spring Bean", "Cung cấp chức năng đăng nhập, đổi mật khẩu, xác thực phiên.")
        Component(emailComp, "E-mail Component", "Spring Bean", "Gửi email tới khách hàng qua hệ thống Exchange.")
        Component(mainframeFacade, "Mainframe Banking System Facade", "Spring Bean", "Đóng gói (facade) việc giao tiếp XML/HTTPS với Mainframe Banking System.")
    }

    Rel(spa, signInCtrl, "Gọi API đăng nhập", "JSON / HTTPS")
    Rel(spa, resetPwdCtrl, "Gọi API đặt lại mật khẩu", "JSON / HTTPS")
    Rel(spa, accountsCtrl, "Lấy tóm tắt tài khoản", "JSON / HTTPS")

    Rel(mobileApp, signInCtrl, "Gọi API đăng nhập", "JSON / HTTPS")
    Rel(mobileApp, resetPwdCtrl, "Gọi API đặt lại mật khẩu", "JSON / HTTPS")
    Rel(mobileApp, accountsCtrl, "Lấy tóm tắt tài khoản", "JSON / HTTPS")

    Rel(signInCtrl, securityComp, "Xác thực thông tin đăng nhập")
    Rel(resetPwdCtrl, securityComp, "Tạo token đặt lại mật khẩu")
    Rel(resetPwdCtrl, emailComp, "Gửi email chứa link đặt lại mật khẩu")
    Rel(accountsCtrl, mainframeFacade, "Lấy thông tin tài khoản")

    Rel(securityComp, database, "Đọc/ghi user & mật khẩu đã băm", "JDBC")
    Rel(emailComp, email, "Gửi email", "SMTP")
    Rel(mainframeFacade, mainframe, "Gọi API lõi", "XML / HTTPS")
```

**Bài học từ Level 3:**
- Mọi phụ thuộc bên ngoài ở Level 2 (`spa`, `mobileApp`, `database`, `mainframe`, `email`) đều **khớp 100%** khi zoom vào Level 3.
- Việc tách `Mainframe Banking System Facade` giúp cô lập định dạng `XML/HTTPS` cũ kỹ của Mainframe, không cho nó rò rỉ vào các Controller hay tầng nghiệp vụ (đúng tinh thần **Anti-Corruption Layer / Facade Pattern**).

---

## Level 4: Code / Classes Diagram

Zoom vào Component **`Mainframe Banking System Facade`** để thấy cấu trúc class/interface thực tế bên trong:

```mermaid
classDiagram
    direction TB

    class MainframeBankingSystemFacade {
        <<interface>>
        +getCustomerAccounts(String customerId) List~AccountSummary~
        +transferFunds(TransferCommand command) TransferReceipt
    }

    class XmlMainframeBankingSystemFacade {
        -MainframeHttpClient httpClient
        -XmlPayloadMapper xmlMapper
        +getCustomerAccounts(String customerId) List~AccountSummary~
        +transferFunds(TransferCommand command) TransferReceipt
    }

    class MainframeHttpClient {
        -String endpointUrl
        -Duration timeout
        +postXml(String xmlBody) String
    }

    class XmlPayloadMapper {
        +toAccountQueryXml(String customerId) String
        +fromAccountSummaryXml(String xmlResponse) List~AccountSummary~
        +toTransferXml(TransferCommand command) String
        +fromTransferReceiptXml(String xmlResponse) TransferReceipt
    }

    class AccountSummary {
        <<record>>
        +String accountNumber
        +String accountType
        +BigDecimal balance
        +String currency
    }

    class TransferCommand {
        <<record>>
        +String fromAccount
        +String toAccount
        +BigDecimal amount
        +String referenceNote
    }

    class TransferReceipt {
        <<record>>
        +String transactionId
        +Instant processedAt
        +String status
    }

    XmlMainframeBankingSystemFacade ..|> MainframeBankingSystemFacade : implements
    XmlMainframeBankingSystemFacade --> MainframeHttpClient : sends XML via
    XmlMainframeBankingSystemFacade --> XmlPayloadMapper : maps XML via
    MainframeBankingSystemFacade ..> AccountSummary : returns
    MainframeBankingSystemFacade ..> TransferCommand : accepts
    MainframeBankingSystemFacade ..> TransferReceipt : returns
```

---

## So sánh sự biến đổi qua 4 cấp độ của cùng 1 hệ thống

| Cấp độ | Thứ bạn thấy trên sơ đồ | Độ dài tồn tại |
|---|---|---|
| **Level 1 (Context)** | `Customer` → `Internet Banking System` → `Mainframe` & `Email` | Vài năm |
| **Level 2 (Containers)** | `SPA` + `Mobile` → `API Application (Spring MVC)` → `Oracle DB` / `Mainframe` | Nhiều tháng – vài năm |
| **Level 3 (Components)** | `AccountsSummaryController` → `MainframeBankingSystemFacade` → `Mainframe` | Vài tuần – vài tháng |
| **Level 4 (Classes/Code)** | `XmlMainframeBankingSystemFacade` implements `MainframeBankingSystemFacade`, dùng `XmlPayloadMapper` | Thay đổi liên tục theo code |
