# 00 — Tổng quan dự án ATL

## 1. Nhận diện
- Tên: **HỆ THỐNG QUẢN LÝ VẬN CHUYỂN VÀ GIAO NHẬN HÀNG HÓA**.
- Doanh nghiệp: **Giao Hàng An Tín (ATL)** — An Tin Logistics.
- Lĩnh vực: vận chuyển/giao nhận hàng hóa nội địa.
- Kiến trúc mục tiêu: Microservices, backend Spring Boot, Admin Web, Driver App; phục vụ cả Shop/Partner và khách hàng cá nhân gửi hàng trực tiếp.

## 2. Bài toán
ATL tiếp nhận yêu cầu vận chuyển từ Shop/Partner kinh doanh online và khách hàng cá nhân gửi hàng trực tiếp. Hệ thống quản lý xuyên suốt: hồ sơ khách hàng, onboarding Shop, tiếp nhận yêu cầu gửi hàng, kiểm tra, lấy hàng, tạo vận đơn/kiện sau khi chấp nhận, điều phối, trung chuyển, giao hàng, COD, giao thất bại, hoàn hàng, tra cứu và báo cáo. Request của Shop phải gắn với merchant context đã xác thực; request cá nhân không thuộc Merchant.

## 3. Mục tiêu
1. Quản lý Customer và địa chỉ; Customer có thể là Sender hoặc Recipient trong các request khác nhau.
2. Quản lý Merchant/Shop và địa chỉ Shop, tách biệt với Customer.
3. Tiếp nhận Shipping Request từ hai nguồn: Shop (`SHOP`) và khách hàng cá nhân (`PERSONAL`).
4. Hỗ trợ tích hợp Shop qua Partner API; credential, webhook và các API Merchant nâng cao triển khai theo phạm vi được duyệt.
5. Tiếp nhận, duyệt và theo dõi Shipping Request.
6. Quản lý Shipment/Parcel và tracking sau khi tiếp nhận.
7. Hỗ trợ phân công lấy/giao và cập nhật hành trình qua Driver App.
8. Gửi thông báo trạng thái đến đúng Shop sở hữu request khi tích hợp Shop được triển khai.
9. Ghi nhận giao thành công/thất bại, lý do và COD ở mức phù hợp đồ án.
10. Tra cứu, dashboard, báo cáo và audit log cơ bản.

## 4. Phạm vi
### Bao gồm
- Quản lý Customer và customer_addresses.
- Quản lý Shop đối tác: đăng ký/onboarding, duyệt/kích hoạt/tạm khóa, cấu hình tích hợp.
- Tiếp nhận Shipping Request từ Shop hoặc khách hàng cá nhân; lưu snapshot thông tin giao nhận.
- Partner API cho Shop theo phạm vi được duyệt; không mặc định triển khai toàn bộ Merchant API trong Lab 03.
- Quản lý API credential theo Shop: cấp, thu hồi, xoay vòng; lưu hash/secret an toàn, không lưu plaintext.
- Webhook: cấu hình endpoint, ký request, retry, ghi nhận lịch sử gửi, chống xử lý sự kiện trùng.
- Shipping Request; Shipment/Parcel; pickup; dispatch; tracking; delivery attempt; ngoại lệ cơ bản; COD ghi nhận.
- Driver App: danh sách nhiệm vụ được phân công, cập nhật trạng thái, bằng chứng giao hàng ở mức MVP.
- Admin Web: quản lý vận hành, Shop đối tác, tích hợp, tài xế và báo cáo.
- Phân tách dữ liệu theo bounded context; cách ly dữ liệu theo Merchant cho request nguồn SHOP.

### Không bao gồm
- Xây dựng sàn thương mại điện tử hoặc website bán hàng/catalog/giỏ hàng/checkout thuộc ATL.
- Quản lý tồn kho, ERP đầy đủ, kế toán tổng hợp.
- Hải quan/vận tải quốc tế; tối ưu tuyến chuyên sâu.
- Tích hợp production với các nền tảng bên ngoài khi chưa có hợp đồng/API thực tế.
- Cam kết SLA, thanh toán cước tự động hoặc đối soát tài chính đầy đủ nếu chưa có yêu cầu.

**Lưu ý:** Shop Website không phải thành phần nghiệp vụ lõi của ATL. ATL có thể cung cấp giao diện Client cho khách hàng cá nhân tạo request và hỗ trợ Shop tích hợp; hai kênh này không biến ATL thành website bán hàng.

## 5. Actor
- Customer cá nhân: tạo request gửi hàng trực tiếp và quản lý hồ sơ/địa chỉ theo phạm vi được hỗ trợ.
- Shop Owner/Partner Admin: đăng ký Shop, quản lý thông tin tích hợp, API credentials và webhook.
- Shop Operator: gửi yêu cầu vận chuyển và tra cứu trạng thái trong phạm vi Shop.
- Sender: người gửi của một Shipping Request; có thể là Customer hoặc được xác định từ Merchant/địa chỉ Shop tùy nguồn.
- Recipient: người nhận của một Shipping Request; không bắt buộc có hồ sơ/tài khoản ATL.
- ATL Admin: tài khoản, vai trò, danh mục, cấu hình và phê duyệt Shop.
- Integration/Support Staff: hỗ trợ onboarding, kiểm tra kết nối và xử lý lỗi tích hợp.
- Intake Staff: kiểm tra, chấp nhận/từ chối request.
- Dispatcher: phân công pickup/delivery.
- Warehouse Staff: xác nhận kiện đến/rời hub.
- Driver: nhận nhiệm vụ, cập nhật lấy/giao.
- Operations Manager: theo dõi KPI và báo cáo.

## 6. Thuật ngữ
| Thuật ngữ | Ý nghĩa |
|---|---|
| Merchant | Shop/đối tác kinh doanh online hợp tác với ATL; không phải Customer |
| Customer | Hồ sơ cá nhân tham gia giao nhận; có thể là Sender hoặc Recipient |
| Sender | Người gửi được ghi nhận trên một Shipping Request |
| Recipient | Người nhận được ghi nhận trên một Shipping Request; không bắt buộc có tài khoản |
| `sourceType` | Nguồn tạo request: `SHOP` hoặc `PERSONAL` |
| Partner Integration | Cấu hình kết nối hệ thống Shop với ATL |
| API Credential | Thông tin xác thực của một Shop khi gọi Partner API |
| Webhook Endpoint | URL do Shop đăng ký để nhận sự kiện từ ATL |
| `externalOrderId` | Mã tham chiếu từ hệ thống Shop; có thể không có, chỉ áp dụng cho request nguồn SHOP |
| `shippingRequestId` | Định danh Shipping Request do ATL quản lý |
| `shipmentId` | Định danh Shipment do ATL quản lý; chỉ có sau khi tạo Shipment |
| Shipping Request | Yêu cầu vận chuyển; chưa phải Shipment |
| Shipment | Hồ sơ vận chuyển được tạo theo quy trình riêng sau khi request được chấp nhận |
| Parcel | Kiện vật lý thuộc Shipment |
| Tracking Event | Sự kiện hành trình |
| Pickup | Lấy hàng từ người gửi |
| Delivery Attempt | Một lần giao hàng |
| COD | Tiền thu hộ người gửi từ người nhận |
| Hub | Điểm tập kết/trung chuyển |

## 7. Trạng thái
Phải tách trạng thái Merchant, Shipping Request, Shipment, Parcel, Delivery Attempt và COD/settlement. Không dùng một `status` để mô tả tất cả. Merchant bị tạm khóa không được tạo request nguồn SHOP mới; request PERSONAL không có merchant context. Tạo Shipping Request không tự tạo Shipment hoặc Tracking Number.

## 8. Quy tắc nguồn request và tích hợp Shop
- `sourceType=SHOP`: `merchantId` bắt buộc và phải lấy từ merchant context đã xác thực; `externalOrderId` có thể null.
- `sourceType=PERSONAL`: `merchantId=null`, `senderCustomerId` bắt buộc và `externalOrderId=null`.
- `recipientCustomerId` có thể null ở cả hai nguồn; Recipient không bắt buộc đăng ký Customer.
- Không gộp Merchant và Customer thành một Entity. Lưu snapshot tên, điện thoại và địa chỉ Sender/Recipient trên Shipping Request.
- Customer ID, Merchant ID và Shipping Request ID là tham chiếu logic giữa service; không tạo FK vật lý xuyên database.
- Mỗi Shop có `merchantId` nội bộ duy nhất.
- Mọi Shipping Request được tạo qua Partner API phải gắn với `merchantId` đã xác thực từ credential; không tin `merchantId` do client tự gửi.
- Shop chỉ được truy cập request/shipment thuộc Shop của mình.
- Mọi truy vấn và thao tác phải áp dụng kiểm tra quyền sở hữu ở backend (tenant/partner isolation).
- API credential và webhook secret được quản lý riêng theo Shop; có thể thu hồi/rotate.
- Webhook chỉ gửi sự kiện của đơn thuộc Shop tương ứng.
- Shop Order ID là mã tham chiếu từ hệ thống Shop, không thay thế ATL `shippingRequestId`, `shipmentId` hoặc `trackingNumber`.
- Không truy cập trực tiếp database giữa các service hoặc giữa Shop và ATL.

## 9. Thuật ngữ trạng thái và nguyên tắc
Tách trạng thái Shipping Request, Shipment, Parcel, Delivery Attempt, COD/settlement và trạng thái tích hợp/webhook. `Delivered` biểu thị bàn giao vật lý; `Completed` chỉ dùng khi nghiệp vụ đóng hoàn tất nếu có quy tắc COD/đối soát riêng.

## 10. Các điểm mở
- [ĐÃ CHỐT] Giao nhận nội địa; Shipment có thể gồm nhiều Parcel; Parcel có tracking riêng.
- [ĐÃ CHỐT, LỊCH SỬ] Phương án B ghi nhận ATL phục vụ nhiều Shop; ADR-014 mở rộng mô hình nguồn, thay thế cách hiểu Shop là nguồn duy nhất.
- [ĐÃ CHỐT] ATL phục vụ Shop/Partner và khách hàng cá nhân tạo Shipping Request trực tiếp (phương án C).
- [ĐÃ CHỐT] `externalOrderId` là tham chiếu tùy chọn của Shop; tách biệt với `shippingRequestId`, `shipmentId` và tracking number.
- [ĐỀ XUẤT] Chỉ request được chấp nhận mới tạo Shipment.
- [ĐỀ XUẤT] Một request chuyển tối đa một Shipment ở baseline; cần idempotency.
- [CHƯA XÁC ĐỊNH] Một request có được tách thành nhiều Shipment không.
- [CHƯA XÁC ĐỊNH] Cơ chế xác thực production: API Key + HMAC hay OAuth2 Client Credentials.
- [CHƯA XÁC ĐỊNH] Webhook retry schedule, thời gian lưu log và chính sách versioning.
- [CHƯA XÁC ĐỊNH] Bảng giá, vùng cước, phụ phí, SLA, khối lượng quy đổi.
- [CHƯA XÁC ĐỊNH] COD đối soát chi tiết hay chỉ ghi nhận trạng thái.
- [CHƯA XÁC ĐỊNH] Mức độ mô phỏng hub, chuyến xe và tuyến vận chuyển.
