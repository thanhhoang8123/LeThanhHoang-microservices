# 10 — Decision Log

| ID | Quyết định | Trạng thái | Ghi chú |
|---|---|---|---|
| ADR-001 | ATL là hệ thống logistics nội địa, không phải e-commerce platform | ĐÃ CHỐT | Không thêm catalog/cart/checkout vào lõi ATL |
| ADR-002 | Shipment có thể gồm một hoặc nhiều Parcel | ĐÃ CHỐT | Mỗi Parcel có tracking ID |
| ADR-003 | Một Shipping Request chuyển tối đa một Shipment ở baseline | ĐỀ XUẤT | Cần idempotency; split shipment chưa chốt |
| ADR-004 | Giữ Customer Service và Shipping Request Service đã khởi tạo | ĐÃ CHỐT | Ports 8081/8082; DB ownership độc lập |
| ADR-005 | ATL hỗ trợ nhiều Shop/Partner tích hợp độc lập (phương án B) | ĐÃ CHỐT, GIỮ NHÁNH SHOP | Ghi nhận lịch sử phạm vi Shop; cách hiểu Shop là nguồn duy nhất được ADR-014 thay thế |
| ADR-006 | Shop Order ID tách biệt ATL request/shipment/tracking IDs | ĐÃ CHỐT | `externalOrderId` tùy chọn, chỉ thuộc request SHOP; unique trong phạm vi merchant nếu được cung cấp |
| ADR-007 | Partner API dùng merchant context lấy từ credential, không tin merchantId từ body | ĐÃ CHỐT | Tenant isolation ở backend |
| ADR-008 | Webhook dùng eventId, signature, retry và delivery log | ĐÃ CHỐT VỀ NGUYÊN TẮC | HMAC-SHA256 là đề xuất triển khai MVP |
| ADR-009 | Driver App là ứng dụng nghiệp vụ cho tài xế | ĐÃ CHỐT VỀ PHẠM VI | GPS realtime chưa bắt buộc |
| ADR-010 | Shop Portal quản lý tích hợp, không phải website bán hàng | ĐỀ XUẤT | Có thể để Admin vận hành hộ trong MVP |
| ADR-011 | Partner/Merchant và Webhook có thể là module chung trước khi tách service | ĐỀ XUẤT | Tránh quá nhiều service trong đồ án |
| ADR-012 | Dùng DB outbox + worker trước, chưa cần Kafka/RabbitMQ | ĐỀ XUẤT | Nâng cấp khi có nhu cầu |
| ADR-013 | API Gateway có thể bổ sung sau | CHƯA XÁC ĐỊNH | Không phải điều kiện để hoàn thành MVP |
| ADR-014 | ATL phục vụ cả Shop/Partner và khách hàng cá nhân gửi hàng trực tiếp (phương án C) | ĐÃ CHỐT | Thay thế cách hiểu phương án B chỉ tiếp nhận request từ Shop; giữ tích hợp Shop là một nguồn |
| ADR-015 | Merchant module, xác thực Client, và quy tắc Sender/Recipient cho phương án C | ĐÃ CHỐT | Làm rõ ADR-014; Merchant thuộc Shipping Request Service, không xóa dữ liệu Customer hiện tại |

## ADR-014 — Hai nguồn tạo Shipping Request (2026-12-04)

**Quyết định:** ATL phục vụ Shop/Partner kinh doanh online và khách hàng cá nhân có nhu cầu gửi hàng trực tiếp. Hai nguồn tạo Shipping Request được phân biệt bằng `sourceType`.

- `SHOP`: `merchantId` bắt buộc; `externalOrderId` tùy chọn. Sender thường lấy từ Merchant/địa chỉ lấy hàng.
- `PERSONAL`: `senderCustomerId` bắt buộc; `merchantId=null`, `externalOrderId=null`.
- `recipientCustomerId` có thể null ở cả hai nguồn; Recipient không bắt buộc có hồ sơ hoặc tài khoản ATL.
- Merchant và Customer là hai Entity riêng. Customer có thể là Sender hoặc Recipient ở những request khác nhau.
- Shipping Request lưu snapshot tên, điện thoại và địa chỉ của Sender/Recipient; các ID giữa service chỉ là tham chiếu logic, không tạo FK xuyên database.
- Tạo Shipping Request không tự tạo Shipment hoặc Tracking Number.
- Lab 03 không bắt buộc triển khai toàn bộ Merchant API, API Credential và Webhook.

**Ảnh hưởng lịch sử:** ADR-005 vẫn đúng với tư cách hỗ trợ nhiều Shop độc lập. ADR-014 thay thế phạm vi B-only trước đây, không xóa hoặc phủ nhận lịch sử quyết định đó.

**Chưa quyết định tại thời điểm ADR-014:** database/service ownership của Merchant module; quy tắc xác thực Client cá nhân; Customer `BUSINESS` và các trường business trong mô hình Customer hiện tại; quy tắc xử lý `recipientCustomerId` không hợp lệ; API contract cụ thể cho hai nguồn.

**Cập nhật lịch sử:** Các điểm mở về Merchant ownership, xác thực Client và Recipient được làm rõ tại ADR-015. Các điểm khác chưa được ADR-014 quyết định vẫn giữ nguyên.

## ADR-015 — Merchant ownership và quy tắc Client/Customer (2026-12-04)

**Quyết định**

- Merchant module thuộc Shipping Request Service và sử dụng `shipping_request_db`, gồm `merchants` và `merchant_addresses`. Chưa tạo Merchant Service riêng; có thể tách thành Merchant/Partner Service khi cần API Credential, Partner API và Webhook.
- Lab 03 chưa triển khai đăng nhập cá nhân. Client chỉ tạo Shipping Request và hiển thị kết quả vừa tạo; không cung cấp tra cứu request của người khác bằng cách đoán ID. Xác minh Sender bằng số điện thoại/OTP là định hướng tương lai.
- Admin phải được xác thực trước khi triển khai thực tế.
- Recipient ID nullable. Không có ID thì tạo request bằng snapshot. Có ID thì xác minh Customer tồn tại; không tồn tại trả HTTP 404. Customer INACTIVE không mặc nhiên bị cấm làm Recipient; không yêu cầu Recipient đăng ký ATL.
- Customer là hồ sơ cá nhân; Merchant là Shop/doanh nghiệp. Không gộp Entity và không tạo Customer giả cho Shop.
- Với request `SHOP`, `merchantId` bắt buộc; `senderCustomerId` mặc định null; thông tin Sender lấy từ Merchant/địa chỉ lấy hàng và lưu snapshot.
- Với request `PERSONAL`, `senderCustomerId` bắt buộc; xác minh Customer tồn tại và ACTIVE; lưu snapshot Sender.
- Giữ nguyên `customer_type`, `business_name`, `tax_code` hiện có. Rà soát mức sử dụng trước khi đề xuất loại bỏ; không xóa cột/dữ liệu nếu chưa có kế hoạch migration an toàn.
- Không tạo FK vật lý xuyên database. Việc có FK nội bộ từ `shipping_requests.merchant_id` tới `merchants.id` sẽ được chốt khi hoàn thiện schema.

**Phạm vi:** Đây là cập nhật quyết định thiết kế/tài liệu. Không thay đổi source code, database hay migration.

**Còn cần xác nhận:** quy tắc truy vấn/lịch sử Shipping Request cá nhân sau khi có OTP; chi tiết schema Merchant và uniqueness của địa chỉ; việc tạo FK nội bộ Merchant–Shipping Request; đánh giá và kế hoạch migration cho các trường Customer legacy.
