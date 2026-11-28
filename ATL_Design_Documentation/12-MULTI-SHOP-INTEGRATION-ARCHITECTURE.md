# 12 — Kiến trúc tích hợp nhiều Shop (Phương án B)

## 1. Mục tiêu
ATL là nhà cung cấp dịch vụ vận chuyển cho nhiều Shop độc lập. Mỗi Shop dùng hệ thống riêng (website, OMS, ERP hoặc phần mềm tự phát triển), gọi Partner API của ATL để tạo yêu cầu vận chuyển và nhận trạng thái qua Webhook.

## 2. Mô hình khái niệm
```text
Shop A backend ──┐
Shop B backend ──┼── HTTPS Partner API ── ATL
Shop C backend ──┘                         │
                                          ├── Shipping Request
                                          ├── Shipment / Parcel
                                          ├── Dispatch / Driver
                                          ├── Tracking
                                          └── Webhook Delivery
                                                ├── Shop A endpoint
                                                ├── Shop B endpoint
                                                └── Shop C endpoint
```

## 3. Ranh giới dữ liệu
- `Merchant`: một Shop/đối tác trong ATL.
- `PartnerCredential`: credential dùng cho server-to-server API; có trạng thái, scope, môi trường, thời hạn và metadata rotate/revoke.
- `WebhookSubscription`: endpoint, danh sách event đăng ký, signing secret reference, trạng thái xác minh.
- `ShippingRequest`: thuộc đúng một merchant khi tạo từ Partner API.
- `externalOrderId`: mã đơn trong hệ thống Shop, unique theo cặp `(merchantId, externalOrderId)`.
- `Shipment` và `Parcel`: tài nguyên vận chuyển do ATL quản lý.
- `WebhookEvent` và `WebhookAttempt`: theo dõi phát/gửi sự kiện, không thay thế TrackingEvent.

## 4. Phân quyền và tenant isolation
Mọi request Partner API phải đi qua: xác thực credential → kiểm tra trạng thái merchant/credential → tạo merchant context phía server → áp dụng merchant scope → ghi audit/correlation metadata.

Không dùng `merchantId` do client truyền lên làm căn cứ quyền. Không cho phép đoán ID để xem đơn Shop khác. Không chỉ lọc dữ liệu ở frontend. Không dùng chung credential cho nhiều Shop. Không gửi webhook của Shop này sang endpoint Shop khác.

## 5. API contract MVP
| Method | Endpoint | Mô tả |
|---|---|---|
| POST | `/api/partner/v1/shipping-requests` | Tạo request |
| GET | `/api/partner/v1/shipping-requests/{requestId}` | Tra cứu request trong merchant scope |
| GET | `/api/partner/v1/shipments/{trackingNumber}` | Tra cứu vận đơn trong merchant scope |
| POST | `/api/partner/v1/shipments/{shipmentId}/cancel` | Yêu cầu hủy nếu nghiệp vụ cho phép |

Tạo request cần `externalOrderId`, người gửi/nhận, địa chỉ, thông tin kiện, dịch vụ mong muốn và `Idempotency-Key`. ATL trả `shippingRequestId`; khi tạo Shipment thì trả `shipmentId` và `trackingNumber`.

## 6. Webhook contract
Event tối thiểu: `shipping_request.accepted`, `shipping_request.rejected`, `shipment.created`, `shipment.status_changed`, `shipment.delivered`, `shipment.delivery_failed`, `shipment.returned`.

Envelope gồm `eventId`, `eventType`, `occurredAt`, `merchantId`, `externalOrderId`, `shippingRequestId`, `shipmentId`, `trackingNumber` và `data`.

Headers đề xuất: `X-ATL-Event-Id`, `X-ATL-Timestamp`, `X-ATL-Signature`. Chữ ký HMAC phải quy định chính xác trên raw body và timestamp. Shop xác minh chữ ký, chống replay, lưu eventId đã xử lý và trả HTTP 2xx sau khi chấp nhận event.

## 7. Reliability
- Lưu event vào Outbox cùng transaction cập nhật trạng thái nghiệp vụ.
- Worker gửi bất đồng bộ; retry exponential backoff có giới hạn.
- Ghi từng attempt, HTTP status và thời điểm thử tiếp theo.
- Có trạng thái pending, delivered, retrying, failed/dead-letter.
- Có thao tác replay/resend được phân quyền và audit.
- API tra cứu trạng thái là cơ chế reconcile khi webhook bị bỏ lỡ.
- Event có thể đến trễ hoặc trùng; bên nhận phải xử lý idempotent.

## 8. Bảo mật webhook URL
Khi Shop cấu hình endpoint, phải chống SSRF: chỉ HTTPS ở production, chặn loopback/private/link-local/metadata IP, kiểm tra DNS và redirect, giới hạn port/host theo chính sách. Endpoint cần được xác minh quyền kiểm soát trước khi bật gửi event.

## 9. Mô hình triển khai theo giai đoạn
### MVP đồ án
- ATL Admin tạo/duyệt Shop và cấp API key.
- Partner API tạo request và tra cứu vận đơn.
- Tenant isolation được kiểm thử.
- Shop cấu hình một webhook URL.
- HMAC signature, eventId, outbox DB + worker, retry cơ bản.
- Postman collection và một Shop receiver mẫu để chứng minh tích hợp.
- Driver App cập nhật trạng thái; webhook chuyển trạng thái đến đúng Shop.

### Nâng cao
- Shop Portal tự phục vụ onboarding và quản lý credential.
- OAuth2 Client Credentials, secret vault, rate limit phân tán.
- Nhiều webhook endpoint/version theo Shop.
- Dashboard delivery, replay có lọc, alerting, circuit breaker.
- Message broker khi quy mô và throughput yêu cầu.

## 10. Tiêu chí nghiệm thu cốt lõi
1. Shop A tạo request thành công và nhận mã ATL.
2. Shop B không thể đọc request/shipment của Shop A kể cả khi biết ID.
3. Shop A không thể giả mạo merchantId trong payload để thao tác dữ liệu Shop B.
4. Tạo lại request với cùng idempotency key không tạo bản ghi vận chuyển trùng.
5. Tài xế chỉ cập nhật nhiệm vụ được phân công.
6. Trạng thái vận đơn thay đổi tạo TrackingEvent và WebhookEvent.
7. Webhook gửi đúng endpoint Shop sở hữu đơn, chữ ký xác minh được.
8. Shop receiver xử lý event trùng idempotently.
9. Khi endpoint Shop tạm lỗi, ATL retry; trạng thái vận đơn vẫn được lưu.
10. Shop có thể gọi GET tracking API để đồng bộ lại.
