# 12 — Kiến trúc nguồn Shipping Request và tích hợp Shop (Phương án C)

## 1. Mục tiêu
ATL là nhà cung cấp dịch vụ vận chuyển cho nhiều Shop độc lập và khách hàng cá nhân gửi hàng trực tiếp. Shop dùng hệ thống riêng (website, OMS, ERP hoặc phần mềm tự phát triển); khách hàng cá nhân sử dụng Client của ATL. Đây là hai nguồn độc lập tạo Shipping Request.

## 2. Mô hình khái niệm
```text
Shop A backend ──┐
Shop B backend ──┼── Partner API ─────────┐
Shop C backend ──┘                        │
                                          v
Personal Client ───────────────────> ATL Shipping Request
                                          │
                                  Customer / Merchant APIs
                                          │
                                  Shipment (later flow)
                                          │
                                  Dispatch / Tracking
                                          │
                              Shop Webhook (optional)
```

## 3. Nguồn tạo Shipping Request
| Nguồn | Trường bắt buộc/nullable | Quy tắc |
|---|---|---|
| `SHOP` | `merchantId` bắt buộc; `externalOrderId` tùy chọn; `senderCustomerId` có thể null | Merchant context do server xác thực; Sender thường theo Merchant/địa chỉ lấy hàng |
| `PERSONAL` | `senderCustomerId` bắt buộc; `merchantId=null`; `externalOrderId=null` | Sender là Customer cá nhân |

`recipientCustomerId` nullable cho cả hai nguồn. Recipient không bắt buộc có Customer profile hoặc tài khoản ATL. Mọi request lưu snapshot tên, điện thoại và địa chỉ Sender/Recipient. Tạo request không tự tạo Shipment hoặc Tracking Number.

## 4. Ranh giới dữ liệu
- `Merchant`: một Shop/đối tác kinh doanh online trong ATL; không phải Customer.
- `Customer`: hồ sơ cá nhân tham gia giao nhận; có thể là Sender hoặc Recipient ở các request khác nhau.
- `Sender` và `Recipient`: vai trò trên từng Shipping Request, không phải loại Entity riêng.
- `PartnerCredential`: credential dùng cho server-to-server API; có trạng thái, scope, môi trường, thời hạn và metadata rotate/revoke.
- `WebhookSubscription`: endpoint, danh sách event đăng ký, signing secret reference, trạng thái xác minh.
- `ShippingRequest`: có `sourceType=SHOP` hoặc `PERSONAL`; chỉ request SHOP thuộc một merchant.
- `externalOrderId`: mã đơn trong hệ thống Shop, tùy chọn và unique theo cặp `(merchantId, externalOrderId)` nếu có.
- `senderCustomerId`, `recipientCustomerId`, `merchantId`: ID tham chiếu; không tạo FK xuyên database.
- `shippingRequestId`, `shipmentId` và `trackingNumber` là định danh khác nhau. Shipment/tracking chỉ phát sinh ở quy trình sau.
- `Shipment` và `Parcel`: tài nguyên vận chuyển do ATL quản lý.
- `WebhookEvent` và `WebhookAttempt`: theo dõi phát/gửi sự kiện, không thay thế TrackingEvent.

## 5. Phân quyền và tenant isolation
Mọi request Partner API phải đi qua: xác thực credential → kiểm tra trạng thái merchant/credential → tạo merchant context phía server → áp dụng merchant scope → ghi audit/correlation metadata.

Không dùng `merchantId` do client truyền lên làm căn cứ quyền. Không cho phép đoán ID để xem đơn Shop khác. Không chỉ lọc dữ liệu ở frontend. Không dùng chung credential cho nhiều Shop. Không gửi webhook của Shop này sang endpoint Shop khác.
Quy tắc merchant scope áp dụng cho request SHOP; request PERSONAL không có merchant. Quyền xem/sửa request cá nhân phải được kiểm tra theo Customer/actor policy, không dựa riêng vào ID đoán được.

## 6. API contract Shop
Các endpoint sau là đề xuất cho nhánh SHOP; không yêu cầu triển khai toàn bộ trong Lab 03.
| Method | Endpoint | Mô tả |
|---|---|---|
| POST | `/api/partner/v1/shipping-requests` | Tạo request |
| GET | `/api/partner/v1/shipping-requests/{requestId}` | Tra cứu request trong merchant scope |
| GET | `/api/partner/v1/shipments/{trackingNumber}` | Tra cứu vận đơn trong merchant scope |
| POST | `/api/partner/v1/shipments/{shipmentId}/cancel` | Yêu cầu hủy nếu nghiệp vụ cho phép |

Tạo request nhận `externalOrderId` tùy chọn cùng thông tin người gửi/nhận, địa chỉ và kiện. `merchantId` lấy từ credential context, không lấy làm căn cứ quyền từ payload. ATL trả `shippingRequestId`; chỉ trả `shipmentId`/`trackingNumber` khi Shipment thực sự được tạo ở quy trình riêng.

## 7. Personal Client flow
1. Customer cá nhân tạo Shipping Request với `sourceType=PERSONAL` và `senderCustomerId`.
2. `merchantId` và `externalOrderId` phải null.
3. Recipient có thể không có `recipientCustomerId`; tên, điện thoại và địa chỉ snapshot vẫn được lưu.
4. Shipping Request Service xác minh Customer qua API của Customer Service, không truy cập database service khác.
5. Việc tạo request không tạo Shipment hoặc Tracking Number.

## 8. Webhook contract
Event tối thiểu: `shipping_request.accepted`, `shipping_request.rejected`, `shipment.created`, `shipment.status_changed`, `shipment.delivered`, `shipment.delivery_failed`, `shipment.returned`.

Envelope gồm `eventId`, `eventType`, `occurredAt`, `merchantId`, `externalOrderId`, `shippingRequestId`, `shipmentId`, `trackingNumber` và `data`.

Headers đề xuất: `X-ATL-Event-Id`, `X-ATL-Timestamp`, `X-ATL-Signature`. Chữ ký HMAC phải quy định chính xác trên raw body và timestamp. Shop xác minh chữ ký, chống replay, lưu eventId đã xử lý và trả HTTP 2xx sau khi chấp nhận event.

## 9. Reliability
- Lưu event vào Outbox cùng transaction cập nhật trạng thái nghiệp vụ.
- Worker gửi bất đồng bộ; retry exponential backoff có giới hạn.
- Ghi từng attempt, HTTP status và thời điểm thử tiếp theo.
- Có trạng thái pending, delivered, retrying, failed/dead-letter.
- Có thao tác replay/resend được phân quyền và audit.
- API tra cứu trạng thái là cơ chế reconcile khi webhook bị bỏ lỡ.
- Event có thể đến trễ hoặc trùng; bên nhận phải xử lý idempotent.

## 10. Bảo mật webhook URL
Khi Shop cấu hình endpoint, phải chống SSRF: chỉ HTTPS ở production, chặn loopback/private/link-local/metadata IP, kiểm tra DNS và redirect, giới hạn port/host theo chính sách. Endpoint cần được xác minh quyền kiểm soát trước khi bật gửi event.

## 11. Mô hình triển khai theo giai đoạn
### MVP đồ án
- Lab 03 ưu tiên luồng PERSONAL/Client và kiểm tra Customer qua service API.
- Mô hình dữ liệu hỗ trợ cả nguồn SHOP và PERSONAL.
- Không bắt buộc triển khai toàn bộ Merchant API, API Credential, Shop Portal và Webhook trong Lab 03.
- Nếu triển khai nhánh SHOP, merchant context và tenant isolation vẫn là yêu cầu bắt buộc.

### Nâng cao
- ATL Admin tạo/duyệt Shop và cấp API key.
- Partner API, webhook HMAC, eventId, outbox DB + worker, retry và receiver mẫu.
- Driver App cập nhật trạng thái; webhook chuyển trạng thái đến đúng Shop.
- Shop Portal tự phục vụ onboarding và quản lý credential.
- OAuth2 Client Credentials, secret vault, rate limit phân tán.
- Nhiều webhook endpoint/version theo Shop.
- Dashboard delivery, replay có lọc, alerting, circuit breaker.
- Message broker khi quy mô và throughput yêu cầu.

## 12. Tiêu chí nghiệm thu cốt lõi
1. Request PERSONAL cần senderCustomerId; không nhận merchantId/externalOrderId.
2. Request SHOP cần merchant context; externalOrderId có thể không có.
3. Recipient không có Customer profile vẫn có thể được ghi nhận bằng snapshot.
4. Không thể dùng ID tham chiếu để truy cập trực tiếp database service khác.
5. Tạo request không tự tạo Shipment hoặc Tracking Number.
6. Nếu triển khai Partner API, Shop A không đọc/sửa request của Shop B; merchantId body không thể giả mạo context.
7. Nếu triển khai Webhook, gửi đúng Shop, xử lý event trùng idempotently và retry không rollback trạng thái vận đơn.
