# ATL · Checklist kiểm tra Lab 05

Lê Thanh Hoàng · 2124110130 · Cập nhật 19/12/2026

## Năm yêu cầu tối thiểu của giảng viên

Ô đã đánh dấu thể hiện phần đã triển khai trong mã nguồn. Cột cuối ghi nhận kết quả qua API và log trên môi trường local. Kiểm thử trình duyệt được ghi riêng.

| Yêu cầu | Đã triển khai | Cách chứng minh | Đã chạy thực tế |
|---|---|---|---|
| CRUD ít nhất hai service | ☑ | Tạo, xem, sửa, xóa khách và tài xế. DELETE khách chuyển sang INACTIVE. DELETE tài xế chưa có nhiệm vụ xóa bản ghi. | ☑ |
| Gọi API giữa service | ☑ | Khi tạo yêu cầu, Shipping Request gọi Customer để kiểm tra ACTIVE. Khi phân công, Dispatch gọi Shipment bằng tracking number. | ☑ |
| Message broker | ☑ | Duyệt yêu cầu sinh vận đơn, tạo nhiệm vụ và đồng bộ kết quả giao qua RabbitMQ. | ☑ |
| Giao diện cơ bản | ☑ | React có trang gửi hàng và bốn màn hình quản trị. Build và lint đạt. | ☐ |
| Checklist | ☑ | Bảng này và các bước kiểm thử bên dưới. | ☑ |

Shipping Request còn có CRUD với điều kiện chỉ xóa bản nháp chưa sinh vận đơn. Shipment tạo qua sự kiện, hỗ trợ tra cứu và cập nhật trạng thái, chưa có DELETE. Không tính Shipment vào hai service CRUD.

## Chuẩn bị máy demo

1. Dùng JDK 21, Node.js, MySQL cổng 3306, SQL Server TCP 1433 và RabbitMQ 5672. Chạy [SQL MySQL](../../database/mysql/init-databases.sql) và [SQL Server](../../database/sqlserver/init-databases.sql) đúng hệ quản trị. Script chỉ tạo database còn thiếu. Tài khoản ứng dụng cần quyền tạo và cập nhật bảng trong database tương ứng khi JPA khởi động.
2. Trong mỗi thư mục service, nếu chưa có `.env`, sao chép `.env.example` thành `.env` và điền thông tin kết nối local. Ba service dùng RabbitMQ cần cùng broker và virtual host. Không đưa file chứa mật khẩu lên Git.
3. Mở một terminal cho mỗi thư mục service trong `backend`, chạy theo [lệnh trong README](../../README.md#chạy-local). Shipment cần profile `lab4-demo`, Shipping Request cần `admin-demo,lab4-demo`. Khởi động Customer, Shipment, Dispatch rồi Shipping Request. Chờ cả bốn báo Started trước khi duyệt yêu cầu để các queue đã được khai báo.
4. Trong `frontend`, chạy `npm ci` nếu chưa cài thư viện rồi `npm run dev`. Mở [localhost:5173](http://localhost:5173). Các vai trò trên giao diện chỉ là mô phỏng local.

## Kịch bản kiểm tra theo thứ tự

- [ ] Vào [/admin/customers](http://localhost:5173/admin/customers), thêm và sửa khách. Ghi lại ID số của khách ACTIVE. Dùng khách phụ để thử ngừng hoạt động.
- [ ] Vào [/admin/dispatch](http://localhost:5173/admin/dispatch), tạo tài xế AVAILABLE, sửa khu vực, thử xóa một tài xế phụ chưa có nhiệm vụ.
- [ ] Tại [trang gửi hàng](http://localhost:5173/), thử ID khách đã ngừng hoạt động, mong đợi HTTP 409. Đổi sang khách ACTIVE, thêm một kiện và lưu nháp. Thử sửa, xóa một bản nháp phụ.
- [ ] Vào [/admin/requests](http://localhost:5173/admin/requests), gửi bản nháp rồi duyệt yêu cầu SUBMITTED. Ghi ID yêu cầu. Khi duyệt, hệ thống lưu sự kiện vào outbox để gửi `shipping-request.accepted`.
- [ ] Làm mới [/admin/shipments](http://localhost:5173/admin/shipments). Kiểm tra mã vận đơn và tracking. Sự kiện `shipment.created` được chuyển đến hai queue riêng để liên kết yêu cầu và tạo nhiệm vụ. Đối chiếu mã vận đơn với trang điều phối.
- [ ] Phân công tài xế. Dispatch gọi Shipment API trước khi lưu. Thử PATCH thẳng sang DELIVERED bằng Postman, mong đợi 409. Đi lần lượt ASSIGNED → PICKED_UP → OUT_FOR_DELIVERY → DELIVERED. Kiểm tra tài xế trở lại AVAILABLE và vận đơn chuyển DELIVERED sau sự kiện `delivery.status-updated`.
- [ ] Với yêu cầu khác, thử FAILED_DELIVERY khi đang giao. Thiếu lý do phải trả 400. Nhập lý do, xác nhận thất bại rồi thử phân công lại.

**Postman** · Import [bộ 21 request](../postman/ATL-Phase1-Lab05.postman_collection.json). Chạy từng request từ trên xuống trên dữ liệu demo. Collection tự lưu ID. Ở bước 10, 11 và 17, nếu sự kiện chưa xử lý xong, chờ rồi chạy lại chính bước đọc đó. Bước 11 tìm ID yêu cầu trong 50 nhiệm vụ mới nhất. Các bước cuối ngừng hoạt động khách mẫu và thử xóa tài xế. Lịch sử vận đơn và nhiệm vụ vẫn được giữ lại.

## Kết quả và việc còn lại

- [x] Maven chạy 5 test Customer, 17 test Shipping Request và 2 test Dispatch thành công khi loại lớp ApplicationTests cần hạ tầng. Shipment biên dịch thành công, chưa có test riêng.
- [x] Vite build và Oxlint thành công. Đã kiểm tra cú pháp JavaScript và JSON của 21 request sau khi thay biến mẫu.
- [x] Ngày 18/12, tắt Shipment rồi duyệt yêu cầu 5. Bật lại dịch vụ tạo SHP-5 và TSK-SHP-5 mà không duyệt lại.
- [x] Ngày 19/12, kiểm tra CRUD khách và tài xế, xóa nháp, hủy yêu cầu và chặn khách INACTIVE. SHP-9 từ chối giao thất bại thiếu lý do, ghi nhận FAILED_DELIVERY khi đủ lý do và chuyển DELIVERED sau khi phân công lại.
- [ ] Kiểm tra toàn bộ luồng từ trình duyệt, quan sát Ready khi dừng consumer và phát lại cùng sự kiện để kiểm tra trùng lặp.
