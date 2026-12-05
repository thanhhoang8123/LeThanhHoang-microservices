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
`Customer` là hồ sơ cá nhân tham gia giao nhận, có thể làm Sender hoặc Recipient. Merchant/Shop không được lưu như Customer. Source hiện tại có `customer_type` với `INDIVIDUAL`/`BUSINESS`, cùng `business_name` và `tax_code`; giữ nguyên các trường/dữ liệu này trong giai đoạn hiện tại. Chỉ đề xuất thay đổi sau khi rà soát cách sử dụng và có kế hoạch migration an toàn; không dùng chúng để gộp Merchant vào Customer.

### customers (đề xuất)
| Cột | Kiểu gợi ý | Ràng buộc/ý nghĩa |
|---|---|---|
| id | BIGINT hoặc UUID | PK |
| customer_code | VARCHAR | UNIQUE |
| customer_type | VARCHAR | Hiện có `INDIVIDUAL`/`BUSINESS`; giữ nguyên đến khi rà soát mức sử dụng |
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
| source_type | VARCHAR | `SHOP` hoặc `PERSONAL`, NOT NULL |
| merchant_id | cùng kiểu `merchants.id` | Bắt buộc khi `source_type=SHOP`, null khi `PERSONAL`; tham chiếu cùng service/database |
| sender_customer_id | BIGINT/UUID theo Customer Service | External reference; bắt buộc với `PERSONAL`, mặc định null với `SHOP` |
| recipient_customer_id | BIGINT/UUID theo Customer Service | External reference nullable; nếu có phải xác minh tồn tại; INACTIVE vẫn được nhận |
| external_order_id | VARCHAR | External reference của Shop, nullable; chỉ áp dụng cho `SHOP` |
| sender_name/phone/address | NVARCHAR/VARCHAR | Snapshot người gửi |
| recipient_name/phone/address | NVARCHAR/VARCHAR | Snapshot người nhận |
| note | NVARCHAR | Ghi chú |
| declared_value | DECIMAL(18,2) | Giá trị khai báo, nếu áp dụng |
| cod_amount | DECIMAL(18,2) | COD, mặc định 0 |
| estimated_fee | DECIMAL(18,2) | Phí dự kiến, nếu áp dụng |
| status | VARCHAR | Trạng thái request |
| shipment_id | VARCHAR | Tham chiếu nullable; chỉ ghi sau khi Shipment được tạo ở quy trình riêng |
| rejection_reason | NVARCHAR | Lý do từ chối |
| created_at/updated_at | DATETIME2 | Thời điểm |

Ràng buộc theo nguồn: `SHOP` cần `merchant_id`; `sender_customer_id` mặc định null; `PERSONAL` cần `sender_customer_id` trỏ tới Customer tồn tại và ACTIVE, đồng thời không có `merchant_id`/`external_order_id`. `recipient_customer_id` luôn tùy chọn; nếu có phải tồn tại nhưng không yêu cầu ACTIVE. Nếu `external_order_id` được cung cấp, unique theo `(merchant_id, external_order_id)`; cách biểu diễn unique có điều kiện phụ thuộc DB. Customer/Shipment IDs là tham chiếu tới service/database khác, không tạo FK xuyên database. `merchant_id` và `request_id` nằm trong cùng Shipping Request Service database; FK nội bộ tới `merchants` là lựa chọn cần chốt khi hoàn thiện schema. Snapshot địa chỉ/tên/điện thoại giữ nguyên thông tin tại thời điểm tạo request.

### Merchant module trong Shipping Request Service
| Bảng | Trách nhiệm | Quan hệ |
|---|---|---|
| merchants | Hồ sơ Shop/Partner, trạng thái hợp tác | Merchant 1—N MerchantAddress |
| merchant_addresses | Địa chỉ lấy hàng/liên hệ thuộc Shop | FK nội bộ tới `merchants` |

Hai bảng thuộc Shipping Request Service và database `shipping_request_db`; hiện chưa tạo Merchant Service riêng. Có thể tách thành Merchant/Partner Service trong tương lai khi cần API Credential, Partner API và Webhook. Merchant và Customer là hai mô hình riêng. Không tạo FK xuyên database tới Customer Service.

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
- `shipments`: id, shipment_code, source_request_id (unique), `merchant_id` nullable, `sender_customer_id`/`recipient_customer_id` nullable external references, `external_order_id` nullable, sender/recipient snapshots, status, cod_amount, timestamps. Tránh cột `customer_id` chung vì không phân biệt vai trò và nguồn request.
- `parcels`: id, shipment_id FK nội bộ, tracking_code unique, description, quantity, actual_weight, dimensions, status.
- `tracking_events`: id, shipment_id/parcel_id, event_code, description, location/hub, occurred_at, recorded_at, actor_id.
- `delivery_attempts`: id, shipment_id/parcel_id, attempt_no, result, failure_reason, attempted_at, driver_id.

## 5. ERD logic hiện tại
```mermaid
erDiagram
  CUSTOMERS ||--o{ CUSTOMER_ADDRESSES : owns
  MERCHANTS ||--o{ MERCHANT_ADDRESSES : owns
  SHIPPING_REQUESTS ||--|{ SHIPPING_REQUEST_PARCELS : contains
  CUSTOMERS ||..o{ SHIPPING_REQUESTS : sender_or_recipient_reference
  MERCHANTS ||--o{ SHIPPING_REQUESTS : shop_source_reference
```
Customer-to-Shipping Request là tham chiếu logic giữa services, không phải FK SQL. Merchant và Shipping Request cùng thuộc Shipping Request Service/database; quan hệ là nội bộ, còn việc tạo FK vật lý sẽ được chốt khi hoàn thiện schema.

## 6. Trạng thái đề xuất
**Shipping Request:** `DRAFT` → `SUBMITTED` → `UNDER_REVIEW` → `ACCEPTED` hoặc `REJECTED`. Có thể `CANCELLED` khi đủ điều kiện. Trạng thái sau convert cần chốt: `CONVERTED` hoặc giữ `ACCEPTED` kèm conversion record.

**Shipment:** `CREATED`, `WAITING_FOR_PICKUP`, `PICKED_UP`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`, `DELIVERY_FAILED`, `RETURNING`, `RETURNED`, `CANCELLED` (đề xuất).

**Parcel:** có thể có trạng thái riêng vì từng kiện có thể đi khác nhau; cần chốt.

**Delivery Attempt:** mỗi lần giao là record riêng, ví dụ `SUCCESS`, `FAILED`, `RESCHEDULED`.

**COD:** tách số phải thu, đã thu, đã nộp/đối soát, chênh lệch. Enum chi tiết cần chốt.

## 7. Index/constraint
Unique request_code/customer_code/tracking_code/shipment_code; index source_type/merchant_id/sender_customer_id/recipient_customer_id/status/created_at; unique có điều kiện `(merchant_id, external_order_id)` khi external ID có giá trị. Check quantity > 0 và amount >= 0. FK chỉ trong cùng DB. Dùng optimistic locking nếu có cập nhật đồng thời. Chống convert trùng bằng unique `source_request_id` và idempotency.

## 8. Schema management
Theo Lab 02 có thể tạo DB rỗng và Hibernate `ddl-auto=update` để tạo/cập nhật bảng sau khi có Entity. Đây là cách thực hành. Với môi trường ổn định nên cân nhắc migration có kiểm soát nếu môn học cho phép. Không dùng `ddl-auto=create` trên DB cần giữ dữ liệu.

Script dữ liệu mẫu MySQL cho Customer nằm tại `database/mysql/customer-sample-data.sql`. Chỉ chạy thủ công trên `customer_db` sau khi Customer Service đã tạo schema; script chỉ thêm hồ sơ/địa chỉ synthetic và có thể chạy lặp. Shipping Request và Parcel nên được tạo qua luồng Client/Admin để kiểm tra validation và trạng thái nghiệp vụ.
