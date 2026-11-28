# 00 — Tổng quan dự án ATL

## 1. Nhận diện
- Tên: **HỆ THỐNG QUẢN LÝ VẬN CHUYỂN VÀ GIAO NHẬN HÀNG HÓA**.
- Doanh nghiệp: **Giao Hàng An Tín (ATL)** — An Tin Logistics.
- Lĩnh vực: vận chuyển/giao nhận hàng hóa nội địa.
- Kiến trúc mục tiêu: Microservices, backend Spring Boot, Admin Web, Driver App và tích hợp nhiều Shop đối tác.

## 2. Bài toán
ATL tiếp nhận yêu cầu vận chuyển từ nhiều nguồn: nhân viên/khách hàng ATL và các Shop đối tác đã đăng ký tích hợp. Hệ thống quản lý xuyên suốt: onboarding Shop, cấp thông tin tích hợp, tiếp nhận yêu cầu gửi hàng, kiểm tra, lấy hàng, tạo vận đơn/kiện, điều phối, trung chuyển, giao hàng, COD, giao thất bại, hoàn hàng, tra cứu, đồng bộ trạng thái và báo cáo. Mọi thao tác phải có phân quyền, định danh đối tác và lịch sử truy vết.

## 3. Mục tiêu
1. Quản lý khách hàng/người gửi và địa chỉ.
2. Quản lý Shop đối tác (Merchant/Partner), trạng thái hợp tác và thông tin tích hợp.
3. Cung cấp API để nhiều Shop tạo Shipping Request và tra cứu vận đơn.
4. Quản lý credential/API Key, webhook endpoint, secret và cấu hình tích hợp theo từng Shop.
5. Tiếp nhận, duyệt và theo dõi Shipping Request.
6. Quản lý Shipment/Parcel và tracking sau khi tiếp nhận.
7. Hỗ trợ phân công lấy/giao và cập nhật hành trình qua Driver App.
8. Gửi Webhook trạng thái vận chuyển đến đúng Shop sở hữu đơn.
9. Ghi nhận giao thành công/thất bại, lý do và COD ở mức phù hợp đồ án.
10. Tra cứu, dashboard, báo cáo và audit log cơ bản.

## 4. Phạm vi
### Bao gồm
- Quản lý khách hàng/người gửi, địa chỉ.
- Quản lý Shop đối tác: đăng ký/onboarding, duyệt/kích hoạt/tạm khóa, cấu hình tích hợp.
- Partner API: xác thực Shop, tạo Shipping Request, lấy mã vận đơn, tra cứu trạng thái.
- Quản lý API credential theo Shop: cấp, thu hồi, xoay vòng; lưu hash/secret an toàn, không lưu plaintext.
- Webhook: cấu hình endpoint, ký request, retry, ghi nhận lịch sử gửi, chống xử lý sự kiện trùng.
- Shipping Request; Shipment/Parcel; pickup; dispatch; tracking; delivery attempt; ngoại lệ cơ bản; COD ghi nhận.
- Driver App: danh sách nhiệm vụ được phân công, cập nhật trạng thái, bằng chứng giao hàng ở mức MVP.
- Admin Web: quản lý vận hành, Shop đối tác, tích hợp, tài xế và báo cáo.
- Phân tách dữ liệu theo bounded context và cách ly dữ liệu theo Shop.

### Không bao gồm
- Xây dựng sàn thương mại điện tử hoặc website bán hàng/catalog/giỏ hàng/checkout thuộc ATL.
- Quản lý tồn kho, ERP đầy đủ, kế toán tổng hợp.
- Hải quan/vận tải quốc tế; tối ưu tuyến chuyên sâu.
- Tích hợp production với các nền tảng bên ngoài khi chưa có hợp đồng/API thực tế.
- Cam kết SLA, thanh toán cước tự động hoặc đối soát tài chính đầy đủ nếu chưa có yêu cầu.

**Lưu ý:** Shop Website demo có thể được tạo như một ứng dụng kiểm thử độc lập hoặc sandbox client, nhưng không phải thành phần nghiệp vụ lõi của ATL. Mục tiêu phương án B là ATL cung cấp nền tảng tích hợp cho nhiều Shop độc lập.

## 5. Actor
- Customer/Người gửi: tạo request trực tiếp nếu được hỗ trợ, quản lý địa chỉ, tra cứu.
- Shop Owner/Partner Admin: đăng ký Shop, quản lý thông tin tích hợp, API credentials và webhook.
- Shop Operator: tạo vận đơn, tra cứu và xem trạng thái trong phạm vi Shop.
- Người nhận: nhận hàng, xác nhận bàn giao; không bắt buộc có tài khoản.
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
| Shop/Partner | Đối tác bán hàng sử dụng dịch vụ vận chuyển ATL |
| Merchant | Chủ thể Shop/đối tác trong ATL |
| Partner Integration | Cấu hình kết nối hệ thống Shop với ATL |
| API Credential | Thông tin xác thực của một Shop khi gọi Partner API |
| Webhook Endpoint | URL do Shop đăng ký để nhận sự kiện từ ATL |
| Shipping Request | Yêu cầu gửi hàng trước khi tiếp nhận chính thức |
| Shipment | Hồ sơ vận chuyển được tạo khi request được chấp nhận |
| Parcel | Kiện vật lý thuộc Shipment |
| Tracking Event | Sự kiện hành trình |
| Pickup | Lấy hàng từ người gửi |
| Delivery Attempt | Một lần giao hàng |
| COD | Tiền thu hộ người gửi từ người nhận |
| Hub | Điểm tập kết/trung chuyển |

## 7. Trạng thái
Phải tách trạng thái Shop/Partner, Shipping Request, Shipment, Parcel, Delivery Attempt và COD/settlement. Không dùng một `status` để mô tả tất cả. Shop bị tạm khóa không được tạo request mới; việc tra cứu đơn cũ và gửi webhook xử lý theo chính sách được cấu hình.

## 8. Quy tắc nền tảng nhiều Shop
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
- [ĐÃ CHỐT] ATL hỗ trợ nhiều Shop/Partner tích hợp độc lập (phương án B).
- [ĐÃ CHỐT] Shop Order ID là external reference; ATL quản lý mã vận đơn và trạng thái vận chuyển.
- [ĐỀ XUẤT] Chỉ request được chấp nhận mới tạo Shipment.
- [ĐỀ XUẤT] Một request chuyển tối đa một Shipment ở baseline; cần idempotency.
- [CHƯA XÁC ĐỊNH] Một request có được tách thành nhiều Shipment không.
- [CHƯA XÁC ĐỊNH] Cơ chế xác thực production: API Key + HMAC hay OAuth2 Client Credentials.
- [CHƯA XÁC ĐỊNH] Webhook retry schedule, thời gian lưu log và chính sách versioning.
- [CHƯA XÁC ĐỊNH] Bảng giá, vùng cước, phụ phí, SLA, khối lượng quy đổi.
- [CHƯA XÁC ĐỊNH] COD đối soát chi tiết hay chỉ ghi nhận trạng thái.
- [CHƯA XÁC ĐỊNH] Mức độ mô phỏng hub, chuyến xe và tuyến vận chuyển.
