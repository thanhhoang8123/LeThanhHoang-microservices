# 07 — Tích hợp giữa các Service và Shop đối tác

## 1. Mục tiêu
Tài liệu này quy định cách ATL giao tiếp nội bộ và tích hợp server-to-server với nhiều Shop. Shop là hệ thống bên ngoài, không phải frontend trực tiếp truy cập database ATL.

## 2. Hai lớp tích hợp
- **Internal service integration:** REST API hoặc event nội bộ giữa các Microservices.
- **External partner integration:** Partner API để Shop tạo/tra cứu yêu cầu vận chuyển; Webhook để ATL chủ động thông báo trạng thái.

## 3. Onboarding Shop
1. Shop gửi yêu cầu đăng ký hợp tác.
2. ATL Admin/Integration Staff kiểm tra thông tin và phê duyệt.
3. ATL tạo `merchantId` và trạng thái `PENDING`/`ACTIVE`.
4. Cấp API credential cho môi trường Sandbox; production credential chỉ cấp khi được duyệt.
5. Shop đăng ký webhook URL; ATL xác minh endpoint bằng challenge hoặc cơ chế xác minh phù hợp.
6. Hai bên kiểm tra chữ ký, event mẫu và API test.
7. Kích hoạt tích hợp; có thể thu hồi hoặc tạm khóa khi có rủi ro.

Shop status đề xuất: `PENDING`, `ACTIVE`, `SUSPENDED`, `REJECTED`, `CLOSED`. Quy tắc cụ thể cần được chốt.

## 4. Partner API
Các endpoint đề xuất:
| Method | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/partner/v1/shipping-requests` | Tạo yêu cầu vận chuyển |
| GET | `/api/partner/v1/shipping-requests/{requestId}` | Tra cứu request |
| GET | `/api/partner/v1/shipments/{trackingNumber}` | Tra cứu vận đơn |
| POST | `/api/partner/v1/shipments/{shipmentId}/cancel` | Yêu cầu hủy nếu hợp lệ |
| GET | `/api/partner/v1/service-options` | Danh sách dịch vụ khả dụng (tùy phạm vi) |

Tất cả endpoint phải xác thực merchant và giới hạn dữ liệu theo merchant context. Không nhận `merchantId` từ body làm căn cứ authorization. Mọi truy vấn theo ID phải kiểm tra record thuộc đúng Shop.

## 5. Định danh đơn
- `externalOrderId`: ID đơn trong hệ thống Shop; unique theo cặp `(merchantId, externalOrderId)`.
- `shippingRequestId`: ID yêu cầu do ATL cấp.
- `shipmentId`: ID vận đơn nội bộ ATL.
- `trackingNumber`: mã tracking công khai do ATL cấp.
- `idempotencyKey`: chống tạo request trùng khi Shop retry.

Không đồng nhất các ID trên. Không dùng `externalOrderId` làm tracking number.

## 6. Webhook
Event đề xuất: `shipping_request.accepted`, `shipping_request.rejected`, `shipment.created`, `shipment.status_changed`, `shipment.delivered`, `shipment.delivery_failed`, `shipment.returned`.

Envelope chuẩn hóa gồm `eventId`, `eventType`, `occurredAt`, `merchantId`, `externalOrderId`, `shippingRequestId`, `shipmentId`, `trackingNumber`, `data`.

Headers đề xuất:
- `X-ATL-Event-Id`
- `X-ATL-Timestamp`
- `X-ATL-Signature`

Chữ ký HMAC-SHA256 trên timestamp + raw request body (quy tắc canonicalization phải được ghi rõ trong API docs). Bên Shop xác minh chữ ký và timestamp, chống replay và lưu eventId đã xử lý.

## 7. Reliability
- Ghi event vào outbox cùng transaction cập nhật trạng thái nghiệp vụ.
- Worker đọc outbox và gửi webhook bất đồng bộ.
- Timeout ngắn, retry exponential backoff có jitter và giới hạn.
- Ghi delivery attempt, HTTP status, response rút gọn, thời điểm thử tiếp theo.
- Có dead-letter/failed state và thao tác resend có audit.
- Không rollback trạng thái vận đơn chỉ vì webhook của Shop lỗi.
- Shop có thể định kỳ gọi GET tracking API để reconcile.

## 8. Bảo mật
- API Key không truyền qua query string.
- Credential có thể revoke/rotate; phân biệt Sandbox và Production.
- Không log API key, webhook secret hoặc dữ liệu cá nhân không cần thiết.
- Rate limit theo merchant.
- Chỉ cho phép HTTPS ở môi trường triển khai thật; local development có thể dùng HTTP.
- CORS không thay thế xác thực server-to-server.
- Kiểm tra SSRF khi cấu hình webhook URL: chặn loopback/private/link-local/internal metadata addresses ở môi trường thật, kiểm tra DNS/rebinding và giới hạn redirect.
- Audit mọi thay đổi credential và webhook endpoint.

## 9. Lỗi và mã phản hồi
Dùng response lỗi nhất quán: `code`, `message`, `correlationId`, `details` (không lộ stack trace). Phân biệt lỗi xác thực, Shop bị khóa, payload sai, duplicate idempotency key, không tìm thấy record trong merchant scope, rate limit và lỗi hệ thống phụ thuộc.

## 10. Phân biệt MVP và production
- **MVP:** API Key, merchant context, tenant isolation, idempotency, webhook HMAC, outbox DB + worker, retry cơ bản, logs và Postman collection.
- **Production nâng cao:** OAuth2 client credentials, secret vault, rate limiting phân tán, IP allowlist tùy đối tác, dashboard delivery, circuit breaker, message broker, SLA và alerting.
