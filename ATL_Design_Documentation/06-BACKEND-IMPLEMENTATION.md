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

## 6. Shipping Request Service
Entity dự kiến: `ShippingRequest`, `ShippingRequestParcel`.

Use cases: tạo request; xem/list/filter; cập nhật khi hợp lệ; submit; accept; reject có lý do; cancel; convert thành Shipment sau khi contract Shipment Service được thiết kế.

API đề xuất:
| Method | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/v1/shipping-requests` | Tạo request |
| GET | `/api/v1/shipping-requests/{id}` | Chi tiết |
| GET | `/api/v1/shipping-requests` | Danh sách/filter |
| PATCH | `/api/v1/shipping-requests/{id}` | Cập nhật |
| POST | `/api/v1/shipping-requests/{id}/submit` | Gửi duyệt |
| POST | `/api/v1/shipping-requests/{id}/accept` | Chấp nhận |
| POST | `/api/v1/shipping-requests/{id}/reject` | Từ chối |
| POST | `/api/v1/shipping-requests/{id}/cancel` | Hủy |

Không tạo endpoint convert giả nếu Shipment Service/ownership chưa được chốt.

## 7. Validation và transaction
Validate tên, phone, email, số lượng kiện > 0, tiền không âm, địa chỉ bắt buộc. Quy tắc format/độ dài cần chốt thay vì tự đoán. Dùng `@Transactional` cho nhiều thao tác DB trong một service. Chống double-submit/duplicate conversion bằng unique constraint/idempotency. Xử lý concurrent update bằng optimistic locking hoặc cơ chế phù hợp.

## 8. Definition of Done
Entity/constraint đúng tài liệu; DTO không lộ Entity; validation/business rules có test; lỗi có code/status; API đã kiểm thử; không truy cập DB service khác; docs/changelog cập nhật.
