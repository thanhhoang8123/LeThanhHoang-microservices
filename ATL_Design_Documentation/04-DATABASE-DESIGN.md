# 04 — Giai đoạn 4: Thiết kế Database

## 1. Nguyên tắc
- Mỗi service sở hữu database riêng; không FK vật lý giữa database khác service.
- External ID dùng để tham chiếu dữ liệu service khác.
- Có `created_at`, `updated_at`; bổ sung actor/audit khi cần.
- Dữ liệu vận hành đã phát sinh không xóa vật lý tùy tiện.
- Tracking history nên append-only; sai thì tạo bản ghi điều chỉnh.
- Dùng DECIMAL cho tiền, không dùng float/double.
- Timestamp lưu UTC ở backend; hiển thị theo giờ Việt Nam.
- Naming: table/column snake_case, Java field camelCase.

## 2. Customer Service — MySQL
### customers (đề xuất)
| Cột | Kiểu gợi ý | Ràng buộc/ý nghĩa |
|---|---|---|
| id | BIGINT hoặc UUID | PK |
| customer_code | VARCHAR | UNIQUE |
| customer_type | VARCHAR | INDIVIDUAL/BUSINESS, cần chốt |
| full_name | VARCHAR | NOT NULL |
| business_name | VARCHAR | NULL |
| phone | VARCHAR | NOT NULL |
| email | VARCHAR | NULL |
| tax_code | VARCHAR | NULL |
| status | VARCHAR | ACTIVE/INACTIVE, đề xuất |
| created_at | DATETIME | NOT NULL |
| updated_at | DATETIME | NOT NULL |

Unique phone/email phụ thuộc chính sách khách hàng doanh nghiệp dùng chung thông tin liên hệ.

### customer_addresses (đề xuất)
| Cột | Kiểu gợi ý | Ràng buộc/ý nghĩa |
|---|---|---|
| id | BIGINT/UUID | PK |
| customer_id | cùng kiểu customers.id | FK nội bộ |
| recipient_name | VARCHAR | NOT NULL |
| phone | VARCHAR | NOT NULL |
| province | VARCHAR | NOT NULL |
| district | VARCHAR | NULL |
| ward | VARCHAR | NULL |
| address_line | VARCHAR | NOT NULL |
| address_type | VARCHAR | PICKUP/RETURN/OTHER, đề xuất |
| is_default | BOOLEAN | NOT NULL |
| created_at/updated_at | DATETIME | NOT NULL |

Quan hệ Customer 1—N CustomerAddress. Không cascade delete lịch sử request.

## 3. Shipping Request Service — SQL Server
### shipping_requests (đề xuất)
| Cột | Kiểu gợi ý | Ý nghĩa |
|---|---|---|
| id | BIGINT IDENTITY hoặc UUID | PK |
| request_code | VARCHAR | UNIQUE, NOT NULL |
| customer_id | VARCHAR/BIGINT | External reference |
| sender_name/phone/address | NVARCHAR/VARCHAR | Snapshot người gửi |
| receiver_name/phone/address | NVARCHAR/VARCHAR | Người nhận |
| note | NVARCHAR | Ghi chú |
| declared_value | DECIMAL(18,2) | Giá trị khai báo |
| cod_amount | DECIMAL(18,2) | COD, mặc định 0 |
| estimated_fee | DECIMAL(18,2) | Phí dự kiến |
| status | VARCHAR | Trạng thái request |
| shipment_id | VARCHAR | External ref, UNIQUE nếu có |
| rejection_reason | NVARCHAR | Lý do từ chối |
| created_at/updated_at | DATETIME2 | Thời điểm |

### shipping_request_parcels (đề xuất)
| Cột | Kiểu gợi ý | Ý nghĩa |
|---|---|---|
| id | BIGINT IDENTITY hoặc UUID | PK |
| request_id | cùng kiểu request.id | FK nội bộ |
| description | NVARCHAR | Mô tả kiện |
| quantity | INT | CHECK > 0 |
| weight_gram | INT | NULL, nếu có thì > 0 |
| length_cm/width_cm/height_cm | DECIMAL(8,2) | Kích thước |
| created_at | DATETIME2 | Thời điểm |

Đây là kiện dự kiến, chưa phải Parcel thực tế thuộc Shipment.

## 4. Shipment/Parcel nếu tách service
- `shipments`: id, shipment_code, source_request_id (unique), customer_id external, sender/receiver snapshots, status, cod_amount, timestamps.
- `parcels`: id, shipment_id FK nội bộ, tracking_code unique, description, quantity, actual_weight, dimensions, status.
- `tracking_events`: id, shipment_id/parcel_id, event_code, description, location/hub, occurred_at, recorded_at, actor_id.
- `delivery_attempts`: id, shipment_id/parcel_id, attempt_no, result, failure_reason, attempted_at, driver_id.

## 5. ERD logic hiện tại
```mermaid
erDiagram
  CUSTOMERS ||--o{ CUSTOMER_ADDRESSES : owns
  SHIPPING_REQUESTS ||--|{ SHIPPING_REQUEST_PARCELS : contains
  CUSTOMERS ||..o{ SHIPPING_REQUESTS : external_reference
```
Liên kết nét chấm là tham chiếu logic giữa services, không phải FK SQL.

## 6. Trạng thái đề xuất
**Shipping Request:** `DRAFT` → `SUBMITTED` → `UNDER_REVIEW` → `ACCEPTED` hoặc `REJECTED`. Có thể `CANCELLED` khi đủ điều kiện. Trạng thái sau convert cần chốt: `CONVERTED` hoặc giữ `ACCEPTED` kèm conversion record.

**Shipment:** `CREATED`, `WAITING_FOR_PICKUP`, `PICKED_UP`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`, `DELIVERY_FAILED`, `RETURNING`, `RETURNED`, `CANCELLED` (đề xuất).

**Parcel:** có thể có trạng thái riêng vì từng kiện có thể đi khác nhau; cần chốt.

**Delivery Attempt:** mỗi lần giao là record riêng, ví dụ `SUCCESS`, `FAILED`, `RESCHEDULED`.

**COD:** tách số phải thu, đã thu, đã nộp/đối soát, chênh lệch. Enum chi tiết cần chốt.

## 7. Index/constraint
Unique request_code/customer_code/tracking_code/shipment_code; index customer_id/status/created_at/tracking_code; check quantity > 0 và amount >= 0. FK chỉ trong cùng DB. Dùng optimistic locking nếu có cập nhật đồng thời. Chống convert trùng bằng unique `source_request_id` và idempotency.

## 8. Schema management
Theo Lab 02 có thể tạo DB rỗng và Hibernate `ddl-auto=update` để tạo/cập nhật bảng sau khi có Entity. Đây là cách thực hành. Với môi trường ổn định nên cân nhắc migration có kiểm soát nếu môn học cho phép. Không dùng `ddl-auto=create` trên DB cần giữ dữ liệu.
