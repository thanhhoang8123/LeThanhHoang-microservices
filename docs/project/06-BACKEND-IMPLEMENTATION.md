# 06 — Giai đoạn 6: Backend từng Microservice

## 1. Cấu trúc lớp
```text
<base-package>/
├── controller/
├── dto/request/
├── dto/response/
├── entity/
├── repository/
├── service/
├── service/impl/
├── mapper/
├── exception/
├── validation/
└── config/
```
Chỉ tạo package khi có chức năng thực tế; có thể tổ chức theo feature khi dự án lớn.

## 2. Trách nhiệm
- Entity: ánh xạ persistence của service.
- Repository: truy vấn database do service sở hữu.
- DTO: hợp đồng API, không phơi bày Entity.
- Mapper: Entity ↔ DTO.
- Service: business rules, transaction, điều phối.
- Controller: HTTP mapping, nhận request, trả response.
- Exception Handler: chuẩn hóa lỗi.
- Config: cấu hình service.

## 3. Thứ tự mỗi use case
Phân tích rule → Entity/constraint → Repository → DTO → Mapper → Service → Controller → Validation/Exception → Test → cập nhật tài liệu.

## 4. Quy chuẩn API
- Resource plural: `/api/v1/customers`, `/api/v1/shipping-requests`.
- GET đọc; POST tạo/hành động; PUT thay thế; PATCH cập nhật một phần; DELETE chỉ khi chính sách cho phép.
- Status code phù hợp: 200, 201, 204, 400, 401, 403, 404, 409, 500, 503.
- Danh sách lớn phải phân trang.
- Không trả password/hash/token hoặc JPA Entity.
- Error response đề xuất: `timestamp`, `status`, `code`, `message`, `path`, `fieldErrors`, `traceId`.

## 5. Customer Service
Entity dự kiến: `Customer`, `CustomerAddress`.

Use cases: tạo customer; lấy chi tiết; danh sách/tìm kiếm; cập nhật; vô hiệu hóa; thêm/sửa/vô hiệu hóa địa chỉ; lấy địa chỉ theo customer; đặt địa chỉ mặc định với quy tắc không có nhiều default trái chính sách.

API đề xuất:
| Method | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/v1/customers` | Tạo |
| GET | `/api/v1/customers/{id}` | Chi tiết |
| GET | `/api/v1/customers` | Danh sách/tìm |
| PUT/PATCH | `/api/v1/customers/{id}` | Cập nhật |
| PATCH | `/api/v1/customers/{id}/status` | Đổi trạng thái |
| POST | `/api/v1/customers/{id}/addresses` | Thêm địa chỉ |
| GET | `/api/v1/customers/{id}/addresses` | Danh sách địa chỉ |
| PUT/PATCH | `/api/v1/addresses/{id}` | Cập nhật |
| DELETE | `/api/v1/addresses/{id}` | Vô hiệu hóa/xóa mềm |

### Trạng thái Lab 03 — xác minh Customer qua RestClient
Shipping Request Service hiện cấu hình URL Customer Service qua `services.customer.url` trong `application.properties` và gọi `GET /api/v1/customers/{id}` bằng RestClient trước khi lưu request. Client chỉ nhận các trường cần cho bước kiểm tra (`id`, `status`); ID phản hồi phải khớp ID yêu cầu và status phải hợp lệ.

- Customer không tồn tại: HTTP 404.
- Sender Customer `INACTIVE`: HTTP 409.
- Không kết nối/timeout: HTTP 503.
- Lỗi HTTP hoặc phản hồi không hợp lệ từ service phụ thuộc: HTTP 502.
- Mọi trường hợp thất bại đều dừng trước thao tác ghi Shipping Request.

Trong source hiện tại, DTO/entity vẫn dùng `customerId` thay vì `senderCustomerId`/`sourceType`; trường này được dùng làm Customer ID của Sender trong luồng cá nhân giai đoạn này. Chưa triển khai luồng SHOP, recipient Customer ID, thay đổi schema/migration hoặc lấy snapshot Sender từ hồ sơ/địa chỉ Customer. Cần đồng bộ hợp đồng DTO và kế hoạch migration trước khi mở rộng hai nguồn.

## 6. Shipping Request Service
Entity dự kiến: `ShippingRequest`, `ShippingRequestParcel`.
Merchant module hiện thuộc Shipping Request Service và cùng dùng database `shipping_request_db`; cần quản lý `Merchant`, `MerchantAddress` tại đây, chưa tạo Merchant Service riêng. Có thể tách về sau nếu cần API Credential, Partner API và Webhook.

Use cases: tạo request từ `SHOP` hoặc `PERSONAL`; xem/list/filter; cập nhật khi hợp lệ; submit; accept; reject có lý do; cancel; convert thành Shipment sau khi contract Shipment Service được thiết kế.

Request cần `sourceType`, snapshot Sender/Recipient, và các ID tham chiếu nullable phù hợp nguồn:
- `SHOP`: `merchantId` bắt buộc, `externalOrderId` tùy chọn, `senderCustomerId` mặc định null; Sender lấy từ Merchant/địa chỉ Shop và lưu snapshot. Merchant context phải do server xác thực, không tin `merchantId` trong body.
- `PERSONAL`: `senderCustomerId` bắt buộc; Customer phải tồn tại và ACTIVE; `merchantId` và `externalOrderId` null.
- `recipientCustomerId` tùy chọn ở cả hai nguồn; Recipient không bắt buộc có hồ sơ hoặc tài khoản.
- Nếu có `recipientCustomerId`, kiểm tra Customer tồn tại; không tìm thấy thì trả 404. Không từ chối Recipient chỉ vì Customer INACTIVE.

Shipping Request Service xác minh Customer được tham chiếu bằng API Customer Service; không đọc database Customer Service. Lưu snapshot tên, điện thoại và địa chỉ để giữ dữ liệu giao nhận tại thời điểm tạo. Tạo Shipping Request không tự tạo Shipment hoặc Tracking Number.

Trong Lab 03, Client cá nhân chưa cần đăng nhập; giao diện chỉ tạo request và hiển thị kết quả vừa tạo. Không cho phép Client truy vấn request của người khác bằng ID đoán được; không cung cấp lịch sử/GET theo ID cho Client chưa xác thực. Xác minh Sender bằng số điện thoại/OTP là định hướng tương lai. Admin phải được xác thực trước khi triển khai thực tế.

API đề xuất:
| Method | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/v1/shipping-requests` | Client tạo request và nhận response ngay |
| POST | `/api/v1/admin/shipping-requests` | Admin demo tạo request |
| GET | `/api/v1/admin/shipping-requests` | Admin demo danh sách/filter |
| GET | `/api/v1/admin/shipping-requests/{id}` | Admin demo xem chi tiết |
| PUT | `/api/v1/admin/shipping-requests/{id}` | Admin demo cập nhật |
| POST | `/api/v1/admin/shipping-requests/{id}/submit` | Admin demo gửi duyệt |
| POST | `/api/v1/admin/shipping-requests/{id}/accept` | Admin demo chấp nhận |
| POST | `/api/v1/admin/shipping-requests/{id}/reject` | Admin demo từ chối |
| POST | `/api/v1/admin/shipping-requests/{id}/cancel` | Admin demo hủy |
| DELETE | `/api/v1/admin/shipping-requests/{id}` | Chỉ xóa cứng request `DRAFT` chưa có Shipment; các trạng thái khác trả 409 |
| GET/POST | `/api/v1/admin/shipping-requests/{requestId}/parcels` | Admin demo xem/thêm kiện dự kiến |
| PUT/DELETE | `/api/v1/admin/shipping-request-parcels/{parcelId}` | Admin demo sửa/xóa kiện dự kiến |

Client không có GET/list/detail/update/cancel API; gọi GET collection sẽ nhận 405 và gọi route detail không có sẽ nhận 404. Admin CRUD chỉ được đăng ký khi bật Spring profile `admin-demo`. Profile và namespace riêng chỉ giúp tách phạm vi demo, không phải cơ chế bảo mật: các Admin API không có authentication/authorization và sẽ truy cập được bởi mọi caller khi profile này bật. Chỉ dùng local trong Lab 03; không bật khi public/Internet. Trước triển khai thực tế, phải bổ sung authentication/authorization Admin. Không tạo endpoint convert giả nếu Shipment Service/ownership chưa được chốt.

Request DTO phải kiểm tra tính hợp lệ theo `sourceType` (các ID bắt buộc/null, `externalOrderId` chỉ dành cho SHOP), đồng thời giữ validation chung cho Sender, Recipient, địa chỉ, COD và kiện. Quy tắc trường nào được client truyền so với trường được xác định từ merchant context phải được thể hiện rõ trong API contract.

## 7. Validation và transaction
Validate tên, phone, email, số lượng kiện > 0, tiền không âm, địa chỉ bắt buộc. Quy tắc format/độ dài cần chốt thay vì tự đoán. Dùng `@Transactional` cho nhiều thao tác DB trong một service. Chống double-submit/duplicate conversion bằng unique constraint/idempotency. Xử lý concurrent update bằng optimistic locking hoặc cơ chế phù hợp.

## 8. Definition of Done
Entity/constraint đúng tài liệu; DTO không lộ Entity; validation/business rules có test; lỗi có code/status; API đã kiểm thử; không truy cập DB service khác; docs/changelog cập nhật.
