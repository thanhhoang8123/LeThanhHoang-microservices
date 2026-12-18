<div align="center">

# Giao Hàng An Tín · ATL

**Hệ thống quản lý vận chuyển và giao nhận hàng hóa nội địa**

![Java 21](https://img.shields.io/badge/Java-21-1E3A5F?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-326B34?style=flat-square&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-126582?style=flat-square&logo=react&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-C4510A?style=flat-square&logo=rabbitmq&logoColor=white)

Lập trình Web 3 · Lab 05 · Giai đoạn 1<br>
**Lê Thanh Hoàng** · MSSV 2124110130

[Kiến trúc](#kiến-trúc) · [Chạy thử](#chạy-thử) · [Checklist](docs/labs/ATL-Lab05-Checklist.md) · [Postman Collection](docs/postman/ATL-Phase1-Lab05.postman_collection.json)

</div>

---

ATL theo dõi một lô hàng từ lúc người gửi khai báo thông tin đến khi tài xế giao hàng. Nhân viên duyệt yêu cầu trước khi hệ thống cấp mã vận đơn. Điều phối viên sau đó phân công tài xế và theo dõi kết quả giao.

## Kiến trúc

Ứng dụng React gọi API của bốn dịch vụ Spring Boot. Mỗi dịch vụ quản lý dữ liệu riêng bằng Spring Data JPA.

| Dịch vụ | Cổng | Cơ sở dữ liệu | Chức năng |
| :--- | :---: | :--- | :--- |
| [Customer](backend/customer-service) | `8081` | MySQL · `customer_db` | Quản lý khách hàng và sổ địa chỉ |
| [Shipping Request](backend/shipping-request-service) | `8082` | SQL Server · `shipping_request_db` | Tiếp nhận, chỉnh sửa và duyệt yêu cầu gửi hàng |
| [Shipment](backend/shipment-service) | `8083` | SQL Server · `shipment_db` | Tạo vận đơn, cấp mã theo dõi và quản lý kiện hàng |
| [Dispatch](backend/dispatch-service) | `8084` | MySQL · `dispatch_db` | Quản lý tài xế, phân công và ghi nhận kết quả giao |

### Từ yêu cầu gửi hàng đến vận đơn

```mermaid
sequenceDiagram
    participant R as Shipping Request
    participant C as Customer
    participant Q as RabbitMQ
    participant S as Shipment
    participant D as Dispatch
    R->>C: Xác minh người gửi
    C-->>R: Khách hàng đang hoạt động
    R->>R: Lưu yêu cầu
    Note over R,Q: Sau khi nhân viên duyệt
    R-)Q: shipping-request.accepted
    Q-)S: Yêu cầu đã duyệt
    S->>S: Tạo vận đơn và mã theo dõi
    S-)Q: shipment.created
    Q-)R: Liên kết mã vận đơn
    Q-)D: Tạo nhiệm vụ chờ phân công
```

- **Đồng bộ qua RestClient.** Shipping Request chờ Customer xác nhận người gửi trước khi lưu. Dispatch kiểm tra trạng thái vận đơn với Shipment trước khi phân công.
- **Bất đồng bộ qua RabbitMQ.** Sau khi duyệt, yêu cầu có thể ở trạng thái `ACCEPTED` trong lúc chờ cấp mã vận đơn. Khi tài xế cập nhật tiến độ, Dispatch phát sự kiện `delivery.status-updated` để Shipment cập nhật trạng thái.

## Chạy thử

**Chuẩn bị** JDK 21, Node.js, npm, MySQL (`3306`), SQL Server (`1433`) và RabbitMQ (`5672`).

1. Chạy [script MySQL](database/mysql/init-databases.sql) và [script SQL Server](database/sqlserver/init-databases.sql) trên hệ quản trị tương ứng.
2. Trong từng thư mục dịch vụ, tạo `.env` từ `.env.example` và điền thông tin kết nối cục bộ.
3. Mở các terminal PowerShell riêng tại thư mục gốc dự án. Chạy từng nhóm lệnh bên dưới.

<details>
<summary><strong>Backend · 4 terminal</strong></summary>

**1 · Customer**

```powershell
cd backend/customer-service
.\mvnw.cmd spring-boot:run
```

**2 · Shipment**

```powershell
cd backend/shipment-service
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=lab4-demo"
```

**3 · Dispatch**

```powershell
cd backend/dispatch-service
.\mvnw.cmd spring-boot:run
```

**4 · Shipping Request**

```powershell
cd backend/shipping-request-service
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=admin-demo,lab4-demo"
```

Profile `lab4-demo` kích hoạt các thành phần RabbitMQ của Shipment và Shipping Request. Profile `admin-demo` bật API quản trị yêu cầu gửi hàng.

</details>

<details>
<summary><strong>Frontend · React và Vite</strong></summary>

```powershell
cd frontend
npm ci
npm run dev
```

</details>

### Thử một lượt giao hàng

| Bước | Màn hình | Thao tác |
| :---: | :--- | :--- |
| 1 | [Khách hàng](http://localhost:5173/admin/customers) | Tạo khách hàng và ghi lại ID. |
| 2 | [Gửi hàng](http://localhost:5173/) | Nhập ID người gửi, địa chỉ và ít nhất một kiện hàng. Gửi yêu cầu. |
| 3 | [Tiếp nhận](http://localhost:5173/admin/requests) | Duyệt yêu cầu ở trạng thái `SUBMITTED`. |
| 4 | [Vận đơn](http://localhost:5173/admin/shipments) | Kiểm tra mã vận đơn và mã theo dõi vừa được cấp. |
| 5 | [Điều phối](http://localhost:5173/admin/dispatch) | Tạo tài xế, phân công, xác nhận lấy hàng và cập nhật kết quả giao. |

> [!NOTE]
> Giai đoạn 1 sử dụng vai trò người dùng giả lập để thực hành cục bộ. Khi giao thất bại, nhân viên cần ghi lý do trước khi phân công lại. Dispatch kiểm tra nhiệm vụ chờ phân công mỗi 60 giây và ghi cảnh báo vào log nếu còn nhiệm vụ chờ.
