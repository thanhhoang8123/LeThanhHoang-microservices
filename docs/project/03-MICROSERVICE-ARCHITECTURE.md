# 03 — Giai đoạn 3: Phân chia Microservices

## 1. Nguyên tắc
Chia theo bounded context và quyền sở hữu nghiệp vụ/dữ liệu, không chia theo màn hình. ATL nhận Shipping Request từ Shop/Partner và khách hàng cá nhân. Mỗi service sở hữu database; service khác chỉ giao tiếp qua API/event contract. Không chia nhỏ quá mức trong MVP.

## 2. Hai service đã khởi tạo
| Thuộc tính | Customer Service | Shipping Request Service |
|---|---|---|
| Artifact | customer-service | shipping-request-service |
| Package | com.atl.customerservice | com.atl.shippingrequestservice |
| Port | 8081 | 8082 |
| DB | MySQL `customer_db` | SQL Server `shipping_request_db` |
| Bảng hiện có / mục tiêu | customers, customer_addresses | shipping_requests, shipping_request_parcels, merchants, merchant_addresses |
| Sở hữu | Hồ sơ Customer và địa chỉ | Shipping Request nguồn SHOP/PERSONAL và kiện dự kiến |

`merchants` và `merchant_addresses` là bảng mục tiêu của Merchant module, chưa phải bảng đã triển khai trong source/database hiện tại.

Shipping Request lưu các ID tham chiếu như `merchantId`, `senderCustomerId`, `recipientCustomerId` cùng snapshot giao nhận; không tạo FK vật lý sang database của service khác và không truy cập MySQL trực tiếp.

## 3. Bounded context / Service mục tiêu
| Context/Service | Trách nhiệm | Dữ liệu sở hữu | Ưu tiên |
|---|---|---|---|
| Customer | Hồ sơ người gửi/khách hàng, địa chỉ | Customer, CustomerAddress | Đã khởi tạo |
| Shipping Request | Tiếp nhận, duyệt, hủy request nguồn SHOP/PERSONAL | ShippingRequest, ShippingRequestParcel | Đã khởi tạo |
| Merchant module (trong Shipping Request Service) | Quản lý Merchant và địa chỉ Shop; có thể mở rộng onboarding/tích hợp sau | Merchant, MerchantAddress trong `shipping_request_db` | Giai đoạn hiện tại; chưa tách service |
| Shipment | Vận đơn, kiện thực tế, tracking code | Shipment, Parcel | Cao |
| Dispatch/Driver | Hồ sơ tài xế, nhiệm vụ pickup/delivery, phân công | Driver, Assignment, DeliveryTask | Cao |
| Tracking | Timeline sự kiện, tra cứu hành trình | TrackingEvent | Có thể gộp Shipment MVP |
| Webhook Delivery | Outbox, gửi sự kiện đến Shop, retry và delivery log | WebhookEvent, WebhookAttempt | Cao |
| COD/Settlement | Thu hộ, nộp và đối soát | CODRecord, Settlement | Sau/MVP đơn giản |
| Identity/Access | User, role, permission, authentication | User, Role, Permission | Cần thiết; có thể gộp ban đầu |
| Reporting | Read model/báo cáo | Read models | Để sau |

**Khuyến nghị triển khai:** giữ hai service hiện có. Merchant module thuộc Shipping Request Service và dùng `shipping_request_db`; chưa tạo Merchant Service riêng. Có thể tách thành Merchant/Partner Service khi phát sinh nhu cầu API Credential, Partner API và Webhook. Shipment + Tracking có thể chung service; Driver/Dispatch và Webhook Delivery bổ sung khi cần. Lab 03 ưu tiên tạo Shipping Request và xác minh Customer qua API, không yêu cầu toàn bộ năng lực tích hợp Shop.

## 4. Kiến trúc tổng thể
```text
Shop A System ─┐
Shop B System ─┼── Partner API ─────┐
Shop C System ─┘                   │
                                    v
Personal Client ────────────> Shipping Request Service <── Admin Web
                                    │
                 ┌──────────────────┴──────────────────┐
                 v                                     v
       Customer Service API                 shipping_request_db
       customer_db                          ├── merchants
                                            ├── merchant_addresses
                                            ├── shipping_requests
                                            └── shipping_request_parcels
                 └────────── ID references ────────────┘
                                    │
                                    v
                         Shipment + Tracking (later)
                                    │
                                    v
                             Dispatch/Driver
                                    │
                     Shop webhook delivery (optional)
```
Sơ đồ logic: hai nguồn tạo request là Shop (`SHOP`) và khách hàng cá nhân (`PERSONAL`). Mỗi service chỉ truy cập database của chính nó. API Gateway và Message Broker không bắt buộc trong MVP; webhook chỉ áp dụng cho Shop khi tích hợp được triển khai.

## 5. Quyền sở hữu dữ liệu và cách ly theo nguồn
- Merchant module trong Shipping Request Service là nguồn dữ liệu chuẩn cho Merchant và `merchant_addresses`, dùng `shipping_request_db`. Credential và webhook subscription chưa thuộc phạm vi hiện tại.
- Customer Service sở hữu Customer và `customer_addresses`; Customer Service và Shipping Request Service vẫn có database riêng.
- Shipping Request Service sở hữu request; request SHOP phải lưu `merchantId` từ merchant context đã xác thực ở server. `senderCustomerId` mặc định null cho SHOP; Sender lấy từ Merchant/địa chỉ Shop và được lưu snapshot. Request PERSONAL phải có `senderCustomerId`, Customer phải tồn tại và ACTIVE, đồng thời không có `merchantId`.
- `recipientCustomerId` là nullable ở cả hai nguồn. Recipient không cần có Customer account.
- Nếu `recipientCustomerId` được cung cấp thì xác minh Customer tồn tại; trả 404 nếu không tìm thấy. Customer INACTIVE vẫn có thể là Recipient.
- Không gộp Customer và Merchant. Snapshot tên, điện thoại và địa chỉ của Sender/Recipient được lưu cùng Shipping Request.
- `externalOrderId` có thể null và chỉ có ý nghĩa đối với request SHOP; nếu có, uniqueness được xét trong phạm vi merchant.
- Shipment Service sở hữu Shipment/Parcel; nếu cần lưu `merchantId`/`externalOrderId` để truy vấn hoặc định tuyến thì các trường này nullable với nguồn PERSONAL. Có thể truy vấn quan hệ qua `shippingRequestId` bằng API nội bộ.
- Webhook Delivery sở hữu trạng thái gửi, retry và delivery logs; không sở hữu trạng thái vận chuyển nghiệp vụ.
- Shop A không thể đọc/sửa dữ liệu Shop B. Backend phải áp dụng tenant/merchant scope ở mọi endpoint SHOP, kể cả tra cứu theo ID; dữ liệu PERSONAL phải được giới hạn theo quyền của Customer/actor.
- Không dùng `merchantId` từ request body làm căn cứ phân quyền. Lấy merchant context từ API credential/token đã xác thực.
- Không tạo FK vật lý xuyên database; không join DB giữa các service.

## 6. Luồng liên service chính
### A. Shop tạo Shipping Request
1. Shop gọi Partner API với credential đã cấp.
2. API xác thực credential, kiểm tra Shop đang ACTIVE và tạo `merchantContext`.
3. Shipping Request Service kiểm tra payload, externalOrderId và idempotency key.
4. Request Service có thể xác minh Customer/địa chỉ được tham chiếu qua Customer Service API nếu có ID Customer.
5. Lưu request với `sourceType=SHOP`, `merchantId`, `externalOrderId` tùy chọn, snapshot Sender/Recipient và kiện dự kiến.
6. Trả `shippingRequestId`; không tạo Shipment hoặc Tracking Number tại bước tạo request. ID vận chuyển chỉ được trả khi quy trình Shipment riêng hoàn tất.
7. Khi capability webhook được triển khai, phát event tương ứng với trạng thái thực tế; không phát `shipment.created` trước khi Shipment được tạo.

### B. Khách hàng cá nhân tạo Shipping Request
1. Customer cá nhân gửi yêu cầu qua Client.
2. Lab 03 chưa có đăng nhập cá nhân: Client chỉ gửi yêu cầu tạo và hiển thị response của request vừa tạo. Sender Customer phải tồn tại và ACTIVE khi Shipping Request Service xác minh qua Customer Service API.
3. Lưu request với `sourceType=PERSONAL`, `merchantId=null`, `externalOrderId=null`, snapshot Sender/Recipient và kiện dự kiến.
4. `recipientCustomerId` có thể null; nếu có, xác minh Customer tồn tại, không yêu cầu Recipient ACTIVE hoặc có tài khoản.
5. Nếu Recipient ID không tồn tại, trả 404; nếu không có ID, tiếp tục bằng snapshot Recipient.
6. Lưu Shipping Request không tạo Shipment hoặc Tracking Number. Không cung cấp truy vấn request cá nhân theo ID đoán được; xác minh người gửi bằng số điện thoại/OTP là định hướng tương lai.

### C. Chuyển Request thành Shipment
1. Request được duyệt.
2. Request Service kiểm tra trạng thái và chống xử lý trùng.
3. Gọi Shipment Service tạo Shipment.
4. Shipment Service bảo đảm `sourceRequestId` unique.
5. Nhận `shipmentId` và tracking codes.
6. Request Service lưu kết quả chuyển đổi.
7. Retry cùng idempotency key không tạo Shipment thứ hai.

### D. Tài xế cập nhật trạng thái
1. Driver đăng nhập và nhận nhiệm vụ đã phân công.
2. Driver App gọi Driver/Dispatch API để cập nhật kết quả.
3. Backend kiểm tra tài xế có quyền cập nhật nhiệm vụ đó và trạng thái chuyển tiếp có hợp lệ.
4. Shipment/Tracking ghi nhận trạng thái và TrackingEvent.
5. Tạo integration event/outbox.
6. Webhook Delivery gửi sự kiện đến subscription của đúng merchant.
7. Ghi kết quả gửi; retry khi lỗi; Shop có thể gọi API tra cứu để đối soát.

## 7. Partner API và tích hợp Shop
Phần này mô tả nhánh SHOP; đây là định hướng tích hợp, không đồng nghĩa Lab 03 phải triển khai toàn bộ Merchant API, credential và webhook.
### API tối thiểu
- `POST /api/partner/v1/shipping-requests` — tạo yêu cầu vận chuyển.
- `GET /api/partner/v1/shipping-requests/{requestId}` — tra cứu yêu cầu thuộc Shop.
- `GET /api/partner/v1/shipments/{trackingNumber}` — tra cứu vận đơn thuộc Shop.
- `POST /api/partner/v1/shipments/{shipmentId}/cancel` — yêu cầu hủy nếu trạng thái cho phép.
- `GET /api/partner/v1/service-options` — lấy dịch vụ vận chuyển khả dụng (nếu triển khai).

Tên endpoint là đề xuất, cần thống nhất API contract trước khi code. Không cung cấp API sửa trực tiếp trạng thái giao hàng cho Shop.

### Payload và định danh
- `externalOrderId`: mã đơn hàng trong hệ thống Shop, duy nhất trong phạm vi một merchant.
- `merchantId`: lấy từ credential context, không tin giá trị do Shop gửi.
- `idempotencyKey`: do Shop gửi cho thao tác tạo request; ATL lưu để chống tạo trùng.
- `trackingNumber`: mã vận đơn do ATL sinh và trả về.
- Mọi response có `requestId`/`correlationId` để truy vết.

## 8. Webhook contract
### Event đề xuất
- `shipping_request.accepted`
- `shipping_request.rejected`
- `shipment.created`
- `shipment.status_changed`
- `shipment.delivered`
- `shipment.delivery_failed`
- `shipment.returned`

### Envelope mẫu
```json
{
  "eventId": "evt_01...",
  "eventType": "shipment.status_changed",
  "occurredAt": "2026-11-28T09:00:00+07:00",
  "merchantId": "mrc_...",
  "externalOrderId": "SHOP-ORDER-1001",
  "shippingRequestId": "sr_...",
  "shipmentId": "shp_...",
  "trackingNumber": "ATL...",
  "data": {
    "status": "DELIVERING",
    "description": "Đang giao hàng"
  }
}
```

### Quy tắc bắt buộc
- Ký webhook bằng HMAC-SHA256 hoặc cơ chế đã chốt; gửi timestamp/signature headers và chống replay.
- Có `eventId` duy nhất; bên nhận phải idempotent, xử lý một event nhiều lần không gây cập nhật lặp.
- Retry có backoff và giới hạn; ghi `attemptCount`, `nextAttemptAt`, HTTP response và trạng thái delivery.
- Có timeout; không giữ request cập nhật trạng thái của tài xế chờ Shop phản hồi.
- Có chức năng resend/replay có kiểm soát.
- Không gửi dữ liệu nhạy cảm không cần thiết trong webhook.
- Webhook chỉ được định tuyến đến endpoint đã xác minh và thuộc đúng merchant.
- Secret phải được bảo vệ; không log credential/signature secret.

## 9. Bảo mật và phân quyền
- Mỗi Shop có credential riêng; cấp/thu hồi/rotate được.
- MVP có thể dùng API Key riêng + HMAC signature; không truyền key trong URL. Lưu hash API key nếu thiết kế cho phép xác minh bằng hash; webhook signing secret cần lưu mã hóa để ký payload.
- Phân biệt tài khoản người dùng Shop (dashboard) và machine credential (server-to-server API).
- Rate limit theo merchant và credential.
- Kiểm tra tenant isolation tại service layer, không chỉ dựa vào frontend.
- Driver chỉ đọc/cập nhật nhiệm vụ được phân công; Admin/Dispatcher có quyền rộng hơn theo role.
- Ghi audit log cho onboarding, cấp key, rotate/revoke, thay đổi webhook URL và thao tác vận hành quan trọng.

## 10. Giao tiếp và độ tin cậy
- REST/JSON đồng bộ cho request/response ban đầu.
- Dùng Outbox Pattern cho việc phát webhook để tránh mất event khi DB commit thành công nhưng gửi HTTP thất bại.
- Retry có giới hạn, timeout, idempotency key, correlation ID.
- Không cần Kafka/RabbitMQ trong MVP; có thể dùng DB outbox + scheduled worker trước.
- API versioning theo `/v1`; có quy trình thay đổi contract.

## 11. Các quyết định cần xác nhận
- API Key + HMAC hay OAuth2 Client Credentials?
- Có cần Shop Portal để Shop tự quản lý API key/webhook hay Admin vận hành hộ?
- Cơ chế số điện thoại/OTP và phạm vi tra cứu lịch sử request cho Client ở giai đoạn sau.
- Đánh giá `customer_type`, `business_name`, `tax_code` và kế hoạch migration trước khi xem xét thay đổi.
- Có cần FK nội bộ từ `shipping_requests.merchant_id` tới `merchants.id` hay chỉ dùng application-level reference.
- Driver App dùng GPS realtime hay chỉ cập nhật vị trí khi tài xế thao tác?
- Webhook retry policy và SLA.
- Shipment/Tracking tách service hay gộp.
