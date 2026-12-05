# 07 — Tích hợp giữa các Service và Shop đối tác

## 1. Mục tiêu
Tài liệu này quy định cách ATL giao tiếp nội bộ và tiếp nhận Shipping Request từ hai nguồn: Shop/Partner và khách hàng cá nhân. Shop là hệ thống bên ngoài, không phải frontend trực tiếp truy cập database ATL. Merchant và Customer là hai đối tượng riêng.

## 2. Hai lớp tích hợp
- **Internal service integration:** REST API hoặc event nội bộ giữa các Microservices.
- **External partner integration:** Partner API để Shop tạo/tra cứu yêu cầu vận chuyển; Webhook để ATL chủ động thông báo trạng thái.
- **Personal Client flow:** Client chưa cần đăng nhập trong Lab 03; chỉ tạo request và hiển thị kết quả vừa tạo. Shipping Request Service xác minh Sender Customer qua Customer Service API, không truy cập database chéo.

## 3. Nguồn tạo Shipping Request
| Nguồn | Điều kiện | Quy tắc |
|---|---|---|
| `SHOP` | `merchantId` bắt buộc, lấy từ merchant context đã xác thực | `externalOrderId` có thể null; `senderCustomerId` mặc định null; Sender theo Merchant/địa chỉ Shop và được lưu snapshot |
| `PERSONAL` | `senderCustomerId` bắt buộc; Customer tồn tại và ACTIVE | `merchantId=null`, `externalOrderId=null`; Sender là Customer cá nhân |

`recipientCustomerId` có thể null ở cả hai nguồn. Nếu có ID thì xác minh Customer tồn tại; không tồn tại trả 404. Customer INACTIVE vẫn được nhận làm Recipient. Mọi request lưu snapshot tên, điện thoại và địa chỉ của Sender/Recipient. Tạo Shipping Request không tạo Shipment hoặc Tracking Number. Không gộp Merchant và Customer; không tạo FK xuyên database.

Trong Lab 03, ưu tiên luồng PERSONAL/Client và việc xác minh Customer qua RestClient. Client chỉ xem kết quả vừa tạo; không cho phép tra cứu request của người khác bằng cách đoán ID. Xác minh người gửi bằng điện thoại/OTP là định hướng tương lai. Admin phải được xác thực trước khi triển khai thực tế. Toàn bộ Partner API, API Credential và Webhook không thuộc phạm vi bắt buộc của Lab 03.

### Trạng thái triển khai Backend giai đoạn 1
`POST /api/v1/shipping-requests` hiện gọi Customer Service tại URL cấu hình `services.customer.url` để xác minh `customerId` của Sender trước khi lưu. RestClient có timeout kết nối/đọc; lỗi được ánh xạ thành 404 (không tồn tại), 409 (Sender INACTIVE), 503 (không kết nối/timeout) hoặc 502 (lỗi/phản hồi không hợp lệ từ service phụ thuộc). Không có truy cập database chéo.

Hợp đồng đang tồn tại chưa có `sourceType`/`senderCustomerId`; `customerId` được dùng cho luồng cá nhân trong giai đoạn này. Shop, `recipientCustomerId` và việc lấy snapshot Sender từ Customer profile chưa được triển khai. Không coi các chức năng này là đã hoàn thành chỉ vì quy tắc kiến trúc đã được chốt.

### Client/Admin API và giới hạn triển khai
Client mặc định chỉ có `POST /api/v1/shipping-requests` và dùng response vừa tạo; các GET/list/detail trên namespace này không được map (GET collection trả 405, detail trả 404). Không có session readback.

CRUD Admin được tách dưới `/api/v1/admin/**` và chỉ đăng ký khi bật profile `admin-demo`. Profile này không thêm authentication/authorization; mọi caller có thể gọi các API Admin khi profile bật. Chỉ dùng cho demo local theo Lab 03, tuyệt đối không public profile này lên Internet. Admin cần được bảo vệ trước khi triển khai thực tế.

## 4. Merchant module và onboarding Shop
Trong giai đoạn hiện tại, `merchants` và `merchant_addresses` thuộc Shipping Request Service và `shipping_request_db`; chưa tạo Merchant Service riêng. Có thể tách thành Merchant/Partner Service khi cần API Credential, Partner API và Webhook.

1. Shop gửi yêu cầu đăng ký hợp tác.
2. ATL Admin/Integration Staff kiểm tra thông tin và phê duyệt.
3. ATL tạo `merchantId` và trạng thái `PENDING`/`ACTIVE`.
4. Cấp API credential cho môi trường Sandbox; production credential chỉ cấp khi được duyệt.
5. Shop đăng ký webhook URL; ATL xác minh endpoint bằng challenge hoặc cơ chế xác minh phù hợp.
6. Hai bên kiểm tra chữ ký, event mẫu và API test.
7. Kích hoạt tích hợp; có thể thu hồi hoặc tạm khóa khi có rủi ro.

Shop status đề xuất: `PENDING`, `ACTIVE`, `SUSPENDED`, `REJECTED`, `CLOSED`. Quy tắc cụ thể cần được chốt.

## 5. Partner API
Các API dưới đây chỉ áp dụng cho nhánh SHOP và là đề xuất tích hợp; không bắt buộc triển khai toàn bộ trong Lab 03.

Các endpoint đề xuất:
| Method | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/partner/v1/shipping-requests` | Tạo yêu cầu vận chuyển |
| GET | `/api/partner/v1/shipping-requests/{requestId}` | Tra cứu request |
| GET | `/api/partner/v1/shipments/{trackingNumber}` | Tra cứu vận đơn |
| POST | `/api/partner/v1/shipments/{shipmentId}/cancel` | Yêu cầu hủy nếu hợp lệ |
| GET | `/api/partner/v1/service-options` | Danh sách dịch vụ khả dụng (tùy phạm vi) |

Tất cả endpoint phải xác thực merchant và giới hạn dữ liệu theo merchant context. Không nhận `merchantId` từ body làm căn cứ authorization. Mọi truy vấn theo ID phải kiểm tra record thuộc đúng Shop.

## 6. Định danh đơn
- `externalOrderId`: ID đơn trong hệ thống Shop; unique theo cặp `(merchantId, externalOrderId)`.
- `shippingRequestId`: ID yêu cầu do ATL cấp.
- `shipmentId`: ID vận đơn nội bộ ATL.
- `trackingNumber`: mã tracking công khai do ATL cấp.
- `idempotencyKey`: chống tạo request trùng khi Shop retry.

`externalOrderId` là tùy chọn đối với request SHOP và null đối với PERSONAL. Không đồng nhất các ID trên. Không dùng `externalOrderId` làm `shippingRequestId`, `shipmentId` hoặc tracking number. Tạo request không tự tạo Shipment.

## 7. Webhook
Event đề xuất: `shipping_request.accepted`, `shipping_request.rejected`, `shipment.created`, `shipment.status_changed`, `shipment.delivered`, `shipment.delivery_failed`, `shipment.returned`.

Envelope chuẩn hóa gồm `eventId`, `eventType`, `occurredAt`, `merchantId`, `externalOrderId`, `shippingRequestId`, `shipmentId`, `trackingNumber`, `data`.

Headers đề xuất:
- `X-ATL-Event-Id`
- `X-ATL-Timestamp`
- `X-ATL-Signature`

Chữ ký HMAC-SHA256 trên timestamp + raw request body (quy tắc canonicalization phải được ghi rõ trong API docs). Bên Shop xác minh chữ ký và timestamp, chống replay và lưu eventId đã xử lý.

## 8. Reliability
- Ghi event vào outbox cùng transaction cập nhật trạng thái nghiệp vụ.
- Worker đọc outbox và gửi webhook bất đồng bộ.
- Timeout ngắn, retry exponential backoff có jitter và giới hạn.
- Ghi delivery attempt, HTTP status, response rút gọn, thời điểm thử tiếp theo.
- Có dead-letter/failed state và thao tác resend có audit.
- Không rollback trạng thái vận đơn chỉ vì webhook của Shop lỗi.
- Shop có thể định kỳ gọi GET tracking API để reconcile.

## 9. Bảo mật
- API Key không truyền qua query string.
- Credential có thể revoke/rotate; phân biệt Sandbox và Production.
- Không log API key, webhook secret hoặc dữ liệu cá nhân không cần thiết.
- Rate limit theo merchant.
- Chỉ cho phép HTTPS ở môi trường triển khai thật; local development có thể dùng HTTP.
- CORS không thay thế xác thực server-to-server.
- Kiểm tra SSRF khi cấu hình webhook URL: chặn loopback/private/link-local/internal metadata addresses ở môi trường thật, kiểm tra DNS/rebinding và giới hạn redirect.
- Audit mọi thay đổi credential và webhook endpoint.

## 10. Lỗi và mã phản hồi
Dùng response lỗi nhất quán: `code`, `message`, `correlationId`, `details` (không lộ stack trace). Phân biệt lỗi xác thực, Shop bị khóa, payload sai, duplicate idempotency key, không tìm thấy record trong merchant scope, rate limit và lỗi hệ thống phụ thuộc.

## 11. Phân biệt MVP và production
- **Lab 03 MVP:** luồng PERSONAL tạo Shipping Request, xác minh Sender/Recipient theo quy tắc Customer, hiển thị kết quả vừa tạo; không yêu cầu đăng nhập cá nhân, toàn bộ Partner API, API Credential hoặc Webhook.
- **Shop integration MVP khi được duyệt:** API Key, merchant context, tenant isolation, idempotency, webhook HMAC, outbox DB + worker, retry cơ bản, logs và Postman collection.
- **Production nâng cao:** OAuth2 client credentials, secret vault, rate limiting phân tán, IP allowlist tùy đối tác, dashboard delivery, circuit breaker, message broker, SLA và alerting.
