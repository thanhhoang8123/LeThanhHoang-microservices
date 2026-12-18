# ATL — Giao Hàng An Tín

Lê Thanh Hoàng · 2124110130 · Lab 05, giai đoạn 1

Java 21, Spring Boot, JPA, RestClient, RabbitMQ và React/Vite.
Xem [checklist và hướng dẫn chạy demo](docs/labs/ATL-Lab05-Checklist.md) và [bộ request Postman](docs/postman/ATL-Phase1-Lab05.postman_collection.json).

| Service | Cổng | Cơ sở dữ liệu | Chức năng |
|---|---:|---|---|
| customer-service | 8081 | MySQL customer_db | Khách gửi hàng, địa chỉ |
| shipping-request-service | 8082 | SQL Server shipping_request_db | Tạo, sửa, duyệt yêu cầu và quản lý kiện |
| shipment-service | 8083 | SQL Server shipment_db | Tạo vận đơn từ sự kiện, tra cứu và cập nhật trạng thái |
| dispatch-service | 8084 | MySQL dispatch_db | Quản lý tài xế, phân công và ghi nhận giao hàng |

Khi tạo yêu cầu, hệ thống gọi Customer API để kiểm tra người gửi. Sau khi duyệt, RabbitMQ chuyển sự kiện để tạo vận đơn và nhiệm vụ. Khi phân công, Dispatch gọi Shipment API để kiểm tra vận đơn rồi gửi các thay đổi trạng thái qua RabbitMQ.

## Chức năng giai đoạn 1

- Quản lý khách hàng, địa chỉ, tài xế và yêu cầu gửi hàng. Chỉ xóa yêu cầu còn là bản nháp.
- Xử lý nhiệm vụ theo thứ tự phân công → lấy hàng → đang giao → giao thành công hoặc ghi lý do thất bại và phân công lại.
- Thống kê nhiệm vụ chờ phân công mỗi 60 giây. Cảnh báo được ghi vào log của Dispatch.

## Chạy local

1. Khởi động MySQL (3306), SQL Server (1433) và RabbitMQ (5672). Chạy [script MySQL](database/mysql/init-databases.sql) và [script SQL Server](database/sqlserver/init-databases.sql).
2. Trong mỗi thư mục dịch vụ, tạo `.env` theo `.env.example`. Chạy Customer và Dispatch bằng `.\mvnw.cmd spring-boot:run`. Với Shipment và Shipping Request, dùng lệnh tương ứng bên dưới trong hai terminal riêng.
3. Trong `frontend`, chạy `npm ci` rồi `npm run dev`. Mở [trang gửi hàng](http://localhost:5173) hoặc [trang quản trị](http://localhost:5173/admin). Vai trò người dùng hiện được mô phỏng để thực hành local.

```powershell
# backend/shipment-service
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=lab4-demo"

# backend/shipping-request-service
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=admin-demo,lab4-demo"
```
