# 03 — Giai đoạn 3: Phân chia Microservices

## 1. Nguyên tắc
Chia theo bounded context và quyền sở hữu nghiệp vụ/dữ liệu, không chia theo màn hình. Một service có thể phục vụ nhiều UI/Shop. Mỗi service sở hữu database; service khác chỉ giao tiếp qua API/event contract. Không chia nhỏ quá mức trong MVP.

## 2. Hai service đã khởi tạo
| Thuộc tính | Customer Service | Shipping Request Service |
|---|---|---|
| Artifact | customer-service | shipping-request-service |
| Package | com.atl.customerservice | com.atl.shippingrequestservice |
| Port | 8081 | 8082 |
| DB | MySQL `customer_db` | SQL Server `shipping_request_db` |
| Bảng dự kiến | customers, customer_addresses | shipping_requests, shipping_request_parcels |
| Sở hữu | Hồ sơ khách hàng, địa chỉ | Yêu cầu gửi hàng |

Shipping Request chỉ lưu `customerId` và `merchantId` dạng external/internal reference phù hợp; không tạo FK vật lý sang database của service khác và không truy cập MySQL trực tiếp.

## 3. Bounded context / Service mục tiêu
| Context/Service | Trách nhiệm | Dữ liệu sở hữu | Ưu tiên |
|---|---|---|---|
| Customer | Hồ sơ người gửi/khách hàng, địa chỉ | Customer, CustomerAddress | Đã khởi tạo |
| Shipping Request | Tiếp nhận, duyệt, hủy request từ Admin/Partner API | ShippingRequest, RequestParcel | Đã khởi tạo |
| Partner/Merchant | Quản lý Shop, onboarding, trạng thái, API credentials, webhook config | Merchant, PartnerCredential, WebhookSubscription | Cao |
| Shipment | Vận đơn, kiện thực tế, tracking code | Shipment, Parcel | Cao |
| Dispatch/Driver | Hồ sơ tài xế, nhiệm vụ pickup/delivery, phân công | Driver, Assignment, DeliveryTask | Cao |
| Tracking | Timeline sự kiện, tra cứu hành trình | TrackingEvent | Có thể gộp Shipment MVP |
| Webhook Delivery | Outbox, gửi sự kiện đến Shop, retry và delivery log | WebhookEvent, WebhookAttempt | Cao |
| COD/Settlement | Thu hộ, nộp và đối soát | CODRecord, Settlement | Sau/MVP đơn giản |
| Identity/Access | User, role, permission, authentication | User, Role, Permission | Cần thiết; có thể gộp ban đầu |
| Reporting | Read model/báo cáo | Read models | Để sau |

**Khuyến nghị triển khai:** giữ hai service hiện có. Bổ sung theo thứ tự: Partner/Merchant capability, Shipment + Tracking (có thể chung service), Driver/Dispatch, Webhook Delivery. Với quy mô đồ án, Partner và Webhook có thể là module trong một service tích hợp ban đầu, sau đó tách khi cần. Không bắt buộc mỗi dòng trong bảng là một Spring Boot app độc lập.

## 4. Kiến trúc tổng thể
```text
Shop A System ─┐
Shop B System ─┼── Partner API ──┐
Shop C System ─┘                 │
                                 v
Admin Web ───────────────> API Layer / Gateway (optional)
Driver App ──────────────> Auth + Driver API
                                 │
     ┌───────────────────────────┼──────────────────────────┐
     v                           v                          v
Partner/Merchant           Customer Service          Shipping Request
     │                           │                          │
     v                           v                          v
partner_db                 customer_db              shipping_request_db
                                 │                          │
                                 └──── REST/API validation ─┘
                                            │
                                            v
                                   Shipment + Tracking
                                            │
                                            v
                                      Dispatch/Driver
                                            │
                         Tracking/Shipment status event
                                            v
                                     Webhook Delivery
                                      /      |      \
                                     v       v       v
                                  Shop A  Shop B   Shop C
```
Sơ đồ logic, không khẳng định phải có API Gateway hoặc Message Broker trong MVP. Webhook Delivery chỉ phát sự kiện đến endpoint của đúng merchant sở hữu đơn.

## 5. Quyền sở hữu dữ liệu và cách ly Shop
- Partner/Merchant Service là nguồn dữ liệu chuẩn cho `merchantId`, trạng thái Shop, credential và webhook subscription.
- Shipping Request Service sở hữu request; mọi request từ Partner API phải lưu `merchantId` đã được xác thực ở server.
- Shipment Service sở hữu Shipment/Parcel; lưu `merchantId` và `externalOrderId` cần thiết để truy vấn/định tuyến sự kiện, hoặc lấy quan hệ qua `shippingRequestId` bằng API nội bộ.
- Webhook Delivery sở hữu trạng thái gửi, retry và delivery logs; không sở hữu trạng thái vận chuyển nghiệp vụ.
- Shop A không thể đọc/sửa dữ liệu Shop B. Backend phải áp dụng tenant/merchant scope ở mọi endpoint, kể cả tra cứu theo ID.
- Không dùng `merchantId` từ request body làm căn cứ phân quyền. Lấy merchant context từ API credential/token đã xác thực.
- Không tạo FK vật lý xuyên database; không join DB giữa các service.

## 6. Luồng liên service chính
### A. Shop tạo Shipping Request
1. Shop gọi Partner API với credential đã cấp.
2. API xác thực credential, kiểm tra Shop đang ACTIVE và tạo `merchantContext`.
3. Shipping Request Service kiểm tra payload, externalOrderId và idempotency key.
4. Request Service xác minh customer/address qua Customer Service nếu nghiệp vụ yêu cầu.
5. Lưu request với `merchantId`, `externalOrderId`, dữ liệu người gửi/nhận và kiện dự kiến.
6. Trả `shippingRequestId`; khi được chấp nhận/chuyển thành Shipment, trả `shipmentId` và `trackingNumber`.
7. Gửi webhook `shipment.created` hoặc `shipping_request.status_changed` theo event contract.

### B. Chuyển Request thành Shipment
1. Request được duyệt.
2. Request Service kiểm tra trạng thái và chống xử lý trùng.
3. Gọi Shipment Service tạo Shipment.
4. Shipment Service bảo đảm `sourceRequestId` unique.
5. Nhận `shipmentId` và tracking codes.
6. Request Service lưu kết quả chuyển đổi.
7. Retry cùng idempotency key không tạo Shipment thứ hai.

### C. Tài xế cập nhật trạng thái
1. Driver đăng nhập và nhận nhiệm vụ đã phân công.
2. Driver App gọi Driver/Dispatch API để cập nhật kết quả.
3. Backend kiểm tra tài xế có quyền cập nhật nhiệm vụ đó và trạng thái chuyển tiếp có hợp lệ.
4. Shipment/Tracking ghi nhận trạng thái và TrackingEvent.
5. Tạo integration event/outbox.
6. Webhook Delivery gửi sự kiện đến subscription của đúng merchant.
7. Ghi kết quả gửi; retry khi lỗi; Shop có thể gọi API tra cứu để đối soát.

## 7. Partner API và tích hợp Shop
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
- Partner/Merchant và Webhook là service riêng hay module chung trong MVP?
- API Key + HMAC hay OAuth2 Client Credentials?
- Có cần Shop Portal để Shop tự quản lý API key/webhook hay Admin vận hành hộ?
- Driver App dùng GPS realtime hay chỉ cập nhật vị trí khi tài xế thao tác?
- Webhook retry policy và SLA.
- Shipment/Tracking tách service hay gộp.
