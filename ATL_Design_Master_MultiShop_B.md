# ATL — MASTER DESIGN DOCUMENTATION (MULTI-SHOP)


---

# TÀI LIỆU: README.md

# ATL — Design Documentation

Bộ tài liệu thiết kế cho **Giao Hàng An Tín (ATL)**.

## Nguyên tắc quan trọng
- ATL là nền tảng quản lý vận chuyển/giao nhận nội địa.
- ATL hỗ trợ nhiều Shop/Partner tích hợp qua Partner API và Webhook.
- Shop có hệ thống bán hàng riêng; ATL không xây dựng catalog, cart hoặc checkout trong lõi logistics.
- Driver App phục vụ tài xế cập nhật pickup/delivery.
- Mỗi Microservice sở hữu database riêng; không truy cập DB chéo.
- Dữ liệu phải được cách ly theo `merchantId`; Shop không thể truy cập dữ liệu Shop khác.
- Không ghi secret thật vào Git/repository.

## Thứ tự đọc
1. `AGENTS.md`
2. `00-PROJECT-OVERVIEW.md`
3. `01-BUSINESS-ANALYSIS.md`
4. `02-FUNCTIONAL-ANALYSIS.md`
5. `03-MICROSERVICE-ARCHITECTURE.md`
6. `04-DATABASE-DESIGN.md`
7. `05-PROJECT-BOOTSTRAP.md`
8. `06-BACKEND-IMPLEMENTATION.md`
9. `07-SERVICE-INTEGRATION.md`
10. `08-TESTING-STRATEGY.md`
11. `09-FRONTEND-AND-DELIVERY.md`
12. `10-DECISIONS.md`
13. `11-CHANGELOG.md`

## Quy tắc cập nhật
- Trước khi code, kiểm tra trạng thái source hiện tại và phân biệt đã triển khai với đề xuất.
- Không tự ý đổi quyết định đã chốt; nếu cần thay đổi, ghi lý do vào `10-DECISIONS.md`.
- Sau mỗi thay đổi kiến trúc/nghiệp vụ, cập nhật tài liệu liên quan và `11-CHANGELOG.md`.
- Không tuyên bố test pass nếu chưa chạy và có kết quả.


---

# TÀI LIỆU: AGENTS.md

# AGENTS — Quy tắc làm việc với dự án ATL

## Bối cảnh không được vi phạm
1. ATL là hệ thống logistics/giao nhận nội địa, không phải nền tảng thương mại điện tử.
2. ATL hỗ trợ nhiều Shop/Partner tích hợp. Shop là tenant/đối tác độc lập.
3. Shop Order ID là external reference; ATL quản lý Shipping Request, Shipment, Parcel và tracking number.
4. Driver App là ứng dụng tác nghiệp cho tài xế.
5. Shop Portal (nếu có) chỉ quản lý tích hợp/vận đơn; không đồng nghĩa website bán hàng.
6. Không thêm catalog/cart/checkout vào lõi ATL.
7. Không cho Shop truy cập trực tiếp database ATL hoặc dữ liệu Shop khác.
8. Mọi request từ Partner API phải gắn merchant context từ credential đã xác thực; không tin merchantId do client tự khai báo.
9. Mọi endpoint tra cứu/thay đổi theo ID phải kiểm tra record thuộc đúng merchant.
10. Tách trạng thái Shipping Request, Shipment, Parcel, Delivery Attempt, COD và webhook delivery.

## Cách làm việc
- Đọc README và các tài liệu liên quan trước khi sửa code.
- Kiểm tra code thực tế trước khi kết luận một chức năng đã có.
- Giữ nguyên công nghệ, package, port và cấu trúc hiện có trừ khi có lý do rõ ràng.
- Không rewrite toàn bộ dự án để thêm một chức năng.
- Ưu tiên MVP có thể chạy, test được; không tạo microservice chỉ để tăng số lượng.
- Giao tiếp service qua API/event contract; không join database xuyên service.
- Partner API cần authentication, authorization, tenant isolation, validation, rate limit phù hợp và idempotency cho thao tác tạo request.
- Webhook cần eventId, signature, timeout, retry, delivery log và khả năng reconcile bằng API.
- Không để webhook thất bại làm rollback trạng thái vận đơn.
- Không commit API key, password, webhook secret hoặc dữ liệu cá nhân thật.
- Mỗi thay đổi phải cập nhật tài liệu và changelog.
- Chạy build/test liên quan và báo cáo kết quả thực tế; không giả định pass.

## Trước khi triển khai tính năng lớn
1. Nêu mục tiêu và phạm vi.
2. Liệt kê file/module/service bị ảnh hưởng.
3. Đề xuất thay đổi API và database.
4. Nêu rủi ro tương thích và bảo mật.
5. Chỉ triển khai sau khi phương án phù hợp với các quyết định đã chốt.


---

# TÀI LIỆU: 00-PROJECT-OVERVIEW.md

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


---

# TÀI LIỆU: 01-BUSINESS-ANALYSIS.md

# 01 — Giai đoạn 1: Phân tích nghiệp vụ tổng thể

## 1. Mô hình doanh nghiệp
ATL là đơn vị giao nhận nội địa. Doanh nghiệp nhận yêu cầu từ khách hàng, kiểm tra điều kiện, tổ chức lấy hàng, phân loại/trung chuyển, giao cho người nhận và xử lý các trường hợp phát sinh.

### Chuỗi giá trị
1. Khách hàng cung cấp thông tin gửi/nhận và kiện.
2. Hệ thống ghi nhận Shipping Request.
3. Nhân viên/hệ thống kiểm tra dữ liệu và điều kiện.
4. ATL chấp nhận hoặc từ chối request.
5. Tổ chức lấy hàng, xác nhận kiện thực tế.
6. Tạo Shipment/Parcel và tracking code.
7. Điều phối lấy hàng, trung chuyển và giao hàng.
8. Ghi nhận kết quả giao; giao lại hoặc hoàn nếu thất bại.
9. Ghi nhận COD và đối soát nếu có.
10. Cung cấp tracking và báo cáo.

## 2. Nhóm khách hàng
- Cá nhân: gửi không thường xuyên, cần thao tác đơn giản.
- Shop/doanh nghiệp: có nhiều yêu cầu, cần lịch sử và tra cứu.
- Khách hàng hợp đồng: có thể có bảng giá riêng [CHƯA XÁC ĐỊNH].
- Người nhận: nhận thông báo/tracking, xác nhận nhận hàng; không mặc định có tài khoản.

## 3. Stakeholder và nhu cầu
| Nhóm | Nhu cầu | Giá trị |
|---|---|---|
| Người gửi | Tạo yêu cầu, biết phí dự kiến, tra cứu | Minh bạch |
| Người nhận | Biết tình trạng, chủ động nhận | Giảm liên hệ thủ công |
| Tiếp nhận | Kiểm tra/duyệt request | Giảm sai sót |
| Điều phối | Phân công, theo dõi nhiệm vụ | Kiểm soát vận hành |
| Tài xế | Xem nhiệm vụ, cập nhật kết quả | Giảm giấy tờ |
| Kho/hub | Ghi nhận kiện đến/rời | Truy vết |
| Quản lý | KPI, sản lượng, COD | Ra quyết định |
| Admin | Tài khoản, role, danh mục | Kiểm soát hệ thống |

## 4. Vấn đề cần giải quyết
- Thông tin người gửi/người nhận phân tán.
- Khó biết kiện đang ở bước nào.
- Phân công thủ công có thể trùng/bỏ sót.
- Thiếu lịch sử khi giao thất bại/hoàn.
- COD có nguy cơ lệch nếu không tách phải thu/đã thu/đã đối soát.
- Thiếu báo cáo theo thời gian, nhân viên, khu vực và trạng thái.

## 5. Actor và quyền
| Actor | Quyền chính | Giới hạn |
|---|---|---|
| Guest | Tra cứu tracking có kiểm soát | Không xem dữ liệu cá nhân đầy đủ |
| Customer | Quản lý hồ sơ/địa chỉ, tạo/xem request của mình | Chỉ dữ liệu thuộc mình |
| Admin | Quản lý user/role/danh mục | Hành động nhạy cảm cần audit |
| Intake Staff | Xem, duyệt/từ chối request | Không sửa dữ liệu ngoài phạm vi |
| Dispatcher | Phân công nhiệm vụ | Không tự ý sửa COD |
| Warehouse Staff | Ghi nhận kiện tại hub | Theo điểm/ca được giao |
| Driver | Xem nhiệm vụ, cập nhật pickup/delivery | Chỉ nhiệm vụ được phân công |
| Operations Manager | Xem báo cáo | Quyền chỉnh sửa theo chính sách |

## 6. Business rules
1. Request cần người gửi, người nhận, địa chỉ lấy và địa chỉ giao.
2. Dữ liệu kiện phải có mô tả và số lượng hợp lệ; cân nặng/kích thước theo chính sách được chốt.
3. Request chưa được chấp nhận không phải Shipment chính thức.
4. Một request chuyển tối đa thành một Shipment trong baseline.
5. Tạo Shipment phải idempotent, chống double-click/retry.
6. Shipment có thể có nhiều Parcel; tracking code Parcel duy nhất.
7. Không xóa vật lý giao dịch vận hành đã phát sinh; dùng trạng thái/audit.
8. Thay đổi trạng thái quan trọng phải lưu thời điểm, actor và reason khi phù hợp.
9. Giao thất bại phải có Delivery Attempt và lý do; không đánh dấu Delivered.
10. Delivered chỉ xác nhận bàn giao vật lý; COD có thể chưa đối soát.
11. Dữ liệu khách hàng/COD chỉ được truy cập theo quyền.
12. Không truy cập chéo database giữa services.
13. Mã tracking phải duy nhất; cách sinh mã cần chốt.
14. Phí, SLA, số lần giao lại, hàng cấm và bồi thường cần chính sách riêng; không tự đặt số.

## 7. Dữ liệu nhạy cảm
Tên, điện thoại, địa chỉ là dữ liệu cá nhân; COD/lịch sử thu hộ là dữ liệu tài chính nghiệp vụ. Tracking công khai chỉ trả thông tin tối thiểu. Hành động quản trị và cập nhật quan trọng cần audit.

## 8. KPI đề xuất
Số request; tỷ lệ accept/reject; tỷ lệ pickup thành công; tỷ lệ giao lần đầu; tỷ lệ giao thất bại/hoàn; thời gian từ tiếp nhận đến giao; COD phải thu/đã thu/chưa đối soát. Công thức và mục tiêu [CHƯA XÁC ĐỊNH].

## 9. Đầu ra giai đoạn
Stakeholder/actor; chuỗi giá trị; phạm vi; business rules; danh sách câu hỏi mở.


---

# TÀI LIỆU: 02-FUNCTIONAL-ANALYSIS.md

# 02 — Giai đoạn 2: Phân tích chức năng và quy trình nghiệp vụ

## 1. Nguyên tắc
Admin/Client là nhóm giao diện/chức năng, không phải tên Microservice. Nhân viên tiếp nhận, điều phối, kho và tài xế có thể dùng chung Staff Portal với quyền khác nhau.

## 2. Client
- Đăng ký/đăng nhập/đăng xuất [cơ chế xác thực cần chốt].
- Xem/cập nhật hồ sơ.
- Quản lý địa chỉ gửi thường dùng.
- Tạo Shipping Request: người gửi, người nhận, địa chỉ, kiện, COD/ghi chú.
- Xem phí dự kiến nếu có bảng giá.
- Xem danh sách/chi tiết request và trạng thái.
- Hủy request khi còn trạng thái cho phép.
- Tra cứu Shipment/Parcel bằng tracking code.
- Xem lịch sử gửi hàng.
- Gửi hỗ trợ/khiếu nại [đề xuất, ngoài MVP nếu thiếu thời gian].

## 3. Admin
- Quản lý tài khoản khách hàng/nhân viên.
- Quản lý role/permission.
- Quản lý danh mục dịch vụ, loại hàng, khu vực, hub nếu cần.
- Quản lý cấu hình.
- Xem dashboard/báo cáo.
- Xem audit log.
Admin không mặc định được sửa mọi trạng thái hoặc số liệu COD mà không có audit.

## 4. Nhân viên nội bộ
**Intake Staff:** xem request mới; kiểm tra; accept/reject có lý do; xác nhận thông tin; khởi tạo chuyển đổi Shipment.

**Dispatcher:** xem việc cần lấy/giao; phân công tài xế; theo dõi; điều chỉnh phân công có audit.

**Warehouse Staff:** xác nhận Parcel đến/rời hub; ghi nhận thiếu/hỏng/sai mã.

**Driver:** xem nhiệm vụ; xác nhận pickup; cập nhật kết quả delivery; ghi lý do thất bại; ghi COD thực thu nếu có.

**Operations Manager:** dashboard, báo cáo, tra cứu sự cố.

## 5. Quy trình
### P-01 Tiếp nhận request
1. Customer nhập thông tin.
2. Client gọi Shipping Request Service.
3. Service validate và lưu request chờ xử lý.
4. Intake Staff kiểm tra.
5. Accept hoặc reject; reject bắt buộc có lý do.
6. Chỉ request đủ điều kiện mới chuyển sang tạo Shipment.

### P-02 Chuyển request thành Shipment
1. Người có quyền kích hoạt.
2. Kiểm tra request đã accept và chưa chuyển.
3. Tạo Shipment/Parcel.
4. Lưu liên kết source request và kết quả.
5. Retry phải trả kết quả cũ hoặc phát hiện đã chuyển, không tạo trùng.
Shipment/Parcel owner cần tuân theo kiến trúc được chốt.

### P-03 Pickup
1. Dispatcher phân công.
2. Driver nhận nhiệm vụ.
3. Driver tới địa chỉ lấy.
4. Xác nhận lấy thành công hoặc ghi thất bại/lý do.
5. Ghi tracking event.
6. Nếu kiểm đếm kiện thực tế, ghi số lượng và người xác nhận.

### P-04 Hub/Trung chuyển
1. Hub nhận Parcel.
2. Nhân viên xác nhận mã, thời gian, hub, actor.
3. Ghi nhận Parcel rời hub.
4. Nếu thiếu/hỏng/sai tuyến, tạo incident và giữ lịch sử.

### P-05 Delivery
1. Dispatcher phân công.
2. Driver nhận nhiệm vụ.
3. Thành công: ghi thời gian và bằng chứng theo chính sách.
4. Thất bại: tạo Delivery Attempt thất bại, có lý do; không đánh dấu Delivered.
5. Quyết định giao lại/hoàn theo chính sách.

### P-06 COD
1. Ghi số COD cần thu.
2. Driver ghi số thực thu.
3. Theo dõi phải thu/đã thu/chênh lệch.
4. Nộp tiền và đối soát là bước riêng nếu nằm trong scope.
5. Delivered không tự động đồng nghĩa COD settled.

### P-07 Return
1. Xác định điều kiện hoàn.
2. Ghi lý do và người phê duyệt nếu cần.
3. Tạo nhiệm vụ hoàn.
4. Theo dõi chiều hoàn.
5. Xác nhận trả lại người gửi.
Số lần giao lại, phí hoàn và thời hạn [CHƯA XÁC ĐỊNH].

## 6. Use case cấp cao
| ID | Use case | Actor | Context/service dự kiến |
|---|---|---|---|
| UC-01 | Quản lý customer | Customer/Admin | Customer |
| UC-02 | Quản lý địa chỉ | Customer | Customer |
| UC-03 | Tạo Shipping Request | Customer | Shipping Request |
| UC-04 | Duyệt request | Intake Staff | Shipping Request |
| UC-05 | Tạo Shipment từ request | Intake/System | Request + Shipment |
| UC-06 | Phân công pickup | Dispatcher | Dispatch |
| UC-07 | Xác nhận pickup | Driver | Dispatch/Pickup |
| UC-08 | Ghi nhận hub in/out | Warehouse | Hub/Tracking |
| UC-09 | Phân công delivery | Dispatcher | Dispatch |
| UC-10 | Ghi nhận Delivery Attempt | Driver | Delivery/Tracking |
| UC-11 | Ghi nhận COD | Driver/Finance | COD |
| UC-12 | Xử lý Return | Operations | Return |
| UC-13 | Tra cứu tracking | Guest/Customer | Tracking/Shipment |
| UC-14 | Quản lý tài khoản/role | Admin | Identity |
| UC-15 | Xem báo cáo | Manager | Reporting |

## 7. Ngoại lệ
Request thiếu/sai dữ liệu; gửi lặp; request đã hủy/từ chối nhưng vẫn chuyển; hai nhân viên cùng duyệt; không lấy được hàng; kiện thiếu/hỏng/sai mã; không liên lạc được người nhận; người nhận từ chối; COD thiếu/thừa; service phụ thuộc timeout; cập nhật sự kiện cũ; truy cập trái quyền. Mỗi lỗi cần error code, message, log và hướng xử lý.

## 8. State transition
Chỉ cho phép transition hợp lệ; kiểm tra trạng thái trước update; lưu actor/time/reason; không xóa tracking event; sửa sai bằng bản ghi điều chỉnh/audit. Enum chi tiết chốt ở giai đoạn 4.

## 9. MVP
Ưu tiên Customer + Address, Shipping Request, duyệt request, Shipment/Parcel tối thiểu, tracking cơ bản, phân công/giao đơn giản, COD ghi nhận, tra cứu và dashboard đơn giản.


---

# TÀI LIỆU: 03-MICROSERVICE-ARCHITECTURE.md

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


---

# TÀI LIỆU: 04-DATABASE-DESIGN.md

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
### customers (đề xuất)
| Cột | Kiểu gợi ý | Ràng buộc/ý nghĩa |
|---|---|---|
| id | BIGINT hoặc UUID | PK |
| customer_code | VARCHAR | UNIQUE |
| customer_type | VARCHAR | INDIVIDUAL/BUSINESS, cần chốt |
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
| customer_id | VARCHAR/BIGINT | External reference |
| sender_name/phone/address | NVARCHAR/VARCHAR | Snapshot người gửi |
| receiver_name/phone/address | NVARCHAR/VARCHAR | Người nhận |
| note | NVARCHAR | Ghi chú |
| declared_value | DECIMAL(18,2) | Giá trị khai báo |
| cod_amount | DECIMAL(18,2) | COD, mặc định 0 |
| estimated_fee | DECIMAL(18,2) | Phí dự kiến |
| status | VARCHAR | Trạng thái request |
| shipment_id | VARCHAR | External ref, UNIQUE nếu có |
| rejection_reason | NVARCHAR | Lý do từ chối |
| created_at/updated_at | DATETIME2 | Thời điểm |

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
- `shipments`: id, shipment_code, source_request_id (unique), customer_id external, sender/receiver snapshots, status, cod_amount, timestamps.
- `parcels`: id, shipment_id FK nội bộ, tracking_code unique, description, quantity, actual_weight, dimensions, status.
- `tracking_events`: id, shipment_id/parcel_id, event_code, description, location/hub, occurred_at, recorded_at, actor_id.
- `delivery_attempts`: id, shipment_id/parcel_id, attempt_no, result, failure_reason, attempted_at, driver_id.

## 5. ERD logic hiện tại
```mermaid
erDiagram
  CUSTOMERS ||--o{ CUSTOMER_ADDRESSES : owns
  SHIPPING_REQUESTS ||--|{ SHIPPING_REQUEST_PARCELS : contains
  CUSTOMERS ||..o{ SHIPPING_REQUESTS : external_reference
```
Liên kết nét chấm là tham chiếu logic giữa services, không phải FK SQL.

## 6. Trạng thái đề xuất
**Shipping Request:** `DRAFT` → `SUBMITTED` → `UNDER_REVIEW` → `ACCEPTED` hoặc `REJECTED`. Có thể `CANCELLED` khi đủ điều kiện. Trạng thái sau convert cần chốt: `CONVERTED` hoặc giữ `ACCEPTED` kèm conversion record.

**Shipment:** `CREATED`, `WAITING_FOR_PICKUP`, `PICKED_UP`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`, `DELIVERY_FAILED`, `RETURNING`, `RETURNED`, `CANCELLED` (đề xuất).

**Parcel:** có thể có trạng thái riêng vì từng kiện có thể đi khác nhau; cần chốt.

**Delivery Attempt:** mỗi lần giao là record riêng, ví dụ `SUCCESS`, `FAILED`, `RESCHEDULED`.

**COD:** tách số phải thu, đã thu, đã nộp/đối soát, chênh lệch. Enum chi tiết cần chốt.

## 7. Index/constraint
Unique request_code/customer_code/tracking_code/shipment_code; index customer_id/status/created_at/tracking_code; check quantity > 0 và amount >= 0. FK chỉ trong cùng DB. Dùng optimistic locking nếu có cập nhật đồng thời. Chống convert trùng bằng unique `source_request_id` và idempotency.

## 8. Schema management
Theo Lab 02 có thể tạo DB rỗng và Hibernate `ddl-auto=update` để tạo/cập nhật bảng sau khi có Entity. Đây là cách thực hành. Với môi trường ổn định nên cân nhắc migration có kiểm soát nếu môn học cho phép. Không dùng `ddl-auto=create` trên DB cần giữ dữ liệu.


---

# TÀI LIỆU: 05-PROJECT-BOOTSTRAP.md

# 05 — Giai đoạn 5: Khởi tạo dự án Spring Boot

## 1. Cấu trúc repository
```text
LeThanhHoang-microservices/
├── AGENTS.md
├── README.md
├── docs/
├── backend/
│   ├── customer-service/
│   │   ├── pom.xml
│   │   └── src/
│   └── shipping-request-service/
│       ├── pom.xml
│       └── src/
├── frontend/
│   ├── admin/
│   └── client/
└── .gitignore
```
`.env` nằm local cạnh project service theo cách cấu hình được chọn; không commit.

## 2. Setup đã biết
| Service | Port | DB | Package |
|---|---:|---|---|
| customer-service | 8081 | MySQL `customer_db` | `com.atl.customerservice` |
| shipping-request-service | 8082 | SQL Server `shipping_request_db` | `com.atl.shippingrequestservice` |

Java 21/Spring Boot 4.2.0 đã được ghi nhận; kiểm tra `pom.xml` và `java -version` trước khi sửa.

## 3. Dependency
Theo Lab 02: Spring Web, Spring Data JPA, Validation và JDBC driver đúng DB. `spring-dotenv` nếu sử dụng `.env`. Không tự thêm Security/JWT, Redis, Kafka, Gateway hoặc thư viện lớn khi chưa được duyệt.

## 4. application.properties mẫu
### Customer
```properties
spring.application.name=customer-service
server.port=8081
spring.datasource.url=jdbc:mysql://localhost:3306/customer_db
spring.datasource.username=root
spring.datasource.password=${MYSQL_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```
Kiểm tra port MySQL thực tế trong Laragon.

### Shipping Request
```properties
spring.application.name=shipping-request-service
server.port=8082
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=shipping_request_db;encrypt=true;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=${SQLSERVER_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```
TCP/IP và port SQL Server phải đúng. `trustServerCertificate=true` chỉ phù hợp môi trường local học tập.

## 5. Secret/environment
- Không hard-code hoặc commit password.
- Không gửi password qua chat/ảnh/log.
- `.env` loader phụ thuộc thư viện, version và working directory.
- Cách kiểm tra độc lập bằng PowerShell:
```powershell
$env:SQLSERVER_PASSWORD = Read-Host "Nhap mat khau SQL Server"
.\mvnw.cmd spring-boot:run
```
Nếu PowerShell env chạy nhưng `.env` không chạy, vấn đề nằm ở cơ chế load `.env`; không vội sửa URL/port/credential.
- `.gitignore` tối thiểu:
```gitignore
**/target/
**/.env
**/.env.*
!.env.example
.idea/
.vscode/
*.log
```

## 6. Build/run
Chạy tại thư mục service:
```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```
Tiêu chí: BUILD SUCCESS; Spring Boot start; Hikari kết nối DB; Hibernate khởi tạo schema; port không xung đột; mỗi service chạy độc lập.

## 7. Git
Một Git repository tại root. Branch đề xuất: `main`, `develop`, `feature/<service>-<feature>`, `fix/<issue>`. Commit message ví dụ `feat(customer): add customer entity`. Không commit `.env`, secret, `target/` hoặc dữ liệu cá nhân thật.


---

# TÀI LIỆU: 06-BACKEND-IMPLEMENTATION.md

# 06 — Giai đoạn 6: Backend từng Microservice

## 1. Cấu trúc lớp
```text
<base-package>/
├── controller/
├── dto/request/
├── dto/response/
├── entity/
├── repository/
├── service/
├── service/impl/
├── mapper/
├── exception/
├── validation/
└── config/
```
Chỉ tạo package khi có chức năng thực tế; có thể tổ chức theo feature khi dự án lớn.

## 2. Trách nhiệm
- Entity: ánh xạ persistence của service.
- Repository: truy vấn database do service sở hữu.
- DTO: hợp đồng API, không phơi bày Entity.
- Mapper: Entity ↔ DTO.
- Service: business rules, transaction, điều phối.
- Controller: HTTP mapping, nhận request, trả response.
- Exception Handler: chuẩn hóa lỗi.
- Config: cấu hình service.

## 3. Thứ tự mỗi use case
Phân tích rule → Entity/constraint → Repository → DTO → Mapper → Service → Controller → Validation/Exception → Test → cập nhật tài liệu.

## 4. Quy chuẩn API
- Resource plural: `/api/v1/customers`, `/api/v1/shipping-requests`.
- GET đọc; POST tạo/hành động; PUT thay thế; PATCH cập nhật một phần; DELETE chỉ khi chính sách cho phép.
- Status code phù hợp: 200, 201, 204, 400, 401, 403, 404, 409, 500, 503.
- Danh sách lớn phải phân trang.
- Không trả password/hash/token hoặc JPA Entity.
- Error response đề xuất: `timestamp`, `status`, `code`, `message`, `path`, `fieldErrors`, `traceId`.

## 5. Customer Service
Entity dự kiến: `Customer`, `CustomerAddress`.

Use cases: tạo customer; lấy chi tiết; danh sách/tìm kiếm; cập nhật; vô hiệu hóa; thêm/sửa/vô hiệu hóa địa chỉ; lấy địa chỉ theo customer; đặt địa chỉ mặc định với quy tắc không có nhiều default trái chính sách.

API đề xuất:
| Method | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/v1/customers` | Tạo |
| GET | `/api/v1/customers/{id}` | Chi tiết |
| GET | `/api/v1/customers` | Danh sách/tìm |
| PUT/PATCH | `/api/v1/customers/{id}` | Cập nhật |
| PATCH | `/api/v1/customers/{id}/status` | Đổi trạng thái |
| POST | `/api/v1/customers/{id}/addresses` | Thêm địa chỉ |
| GET | `/api/v1/customers/{id}/addresses` | Danh sách địa chỉ |
| PUT/PATCH | `/api/v1/addresses/{id}` | Cập nhật |
| DELETE | `/api/v1/addresses/{id}` | Vô hiệu hóa/xóa mềm |

## 6. Shipping Request Service
Entity dự kiến: `ShippingRequest`, `ShippingRequestParcel`.

Use cases: tạo request; xem/list/filter; cập nhật khi hợp lệ; submit; accept; reject có lý do; cancel; convert thành Shipment sau khi contract Shipment Service được thiết kế.

API đề xuất:
| Method | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/v1/shipping-requests` | Tạo request |
| GET | `/api/v1/shipping-requests/{id}` | Chi tiết |
| GET | `/api/v1/shipping-requests` | Danh sách/filter |
| PATCH | `/api/v1/shipping-requests/{id}` | Cập nhật |
| POST | `/api/v1/shipping-requests/{id}/submit` | Gửi duyệt |
| POST | `/api/v1/shipping-requests/{id}/accept` | Chấp nhận |
| POST | `/api/v1/shipping-requests/{id}/reject` | Từ chối |
| POST | `/api/v1/shipping-requests/{id}/cancel` | Hủy |

Không tạo endpoint convert giả nếu Shipment Service/ownership chưa được chốt.

## 7. Validation và transaction
Validate tên, phone, email, số lượng kiện > 0, tiền không âm, địa chỉ bắt buộc. Quy tắc format/độ dài cần chốt thay vì tự đoán. Dùng `@Transactional` cho nhiều thao tác DB trong một service. Chống double-submit/duplicate conversion bằng unique constraint/idempotency. Xử lý concurrent update bằng optimistic locking hoặc cơ chế phù hợp.

## 8. Definition of Done
Entity/constraint đúng tài liệu; DTO không lộ Entity; validation/business rules có test; lỗi có code/status; API đã kiểm thử; không truy cập DB service khác; docs/changelog cập nhật.


---

# TÀI LIỆU: 07-SERVICE-INTEGRATION.md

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


---

# TÀI LIỆU: 08-TESTING-STRATEGY.md

# 08 — Giai đoạn 8: Kiểm thử nghiệp vụ

## 1. Mục tiêu
Kiểm chứng business rules, API contract, phân quyền, tính toàn vẹn dữ liệu và luồng liên service. Không đánh giá chỉ dựa trên HTTP 200.

## 2. Cấp độ
- Unit: service/business rules/state transition.
- Repository/Data: mapping, constraint, query, transaction.
- API: request/response, validation, status.
- Integration: DB và service phụ thuộc.
- End-to-end: request → shipment/tracking/delivery.
- Regression: đảm bảo sửa lỗi không phá chức năng cũ.

## 3. Công cụ
Postman; JUnit 5/Spring Boot Test; MockMvc hoặc WebTestClient; test database riêng. Testcontainers chỉ dùng nếu môi trường cho phép.

## 4. Test cases tối thiểu
| ID | Tình huống | Expected |
|---|---|---|
| TC-CUS-01 | Tạo customer hợp lệ | Tạo thành công |
| TC-CUS-02 | Thiếu tên bắt buộc | 400 validation |
| TC-CUS-03 | Customer ID không tồn tại | 404 |
| TC-CUS-04 | Cập nhật customer | Dữ liệu cập nhật |
| TC-ADR-01 | Thêm địa chỉ hợp lệ | Gắn đúng customer |
| TC-ADR-02 | Đặt địa chỉ mặc định | Không có default trái rule |
| TC-SR-01 | Request hợp lệ, customer tồn tại | Lưu request |
| TC-SR-02 | Customer không tồn tại | Không tạo request |
| TC-SR-03 | Thiếu receiver phone/address | Validation fail |
| TC-SR-04 | COD âm | Validation fail |
| TC-SR-05 | Submit lặp | Không tạo dữ liệu bất hợp lệ |
| TC-SR-06 | Reject không có lý do | Business/validation error |
| TC-SR-07 | Hủy request đã convert | Bị từ chối |
| TC-INT-01 | Customer Service unavailable | Lỗi phụ thuộc, không lưu sai |
| TC-INT-02 | Retry convert cùng key | Không tạo Shipment trùng |
| TC-DEL-01 | Giao thất bại | Attempt FAILED, không Delivered |
| TC-DEL-02 | Giao thành công | Có bàn giao/event |
| TC-COD-01 | Delivered nhưng COD chưa settle | Delivered, COD chưa settled |

Test delivery/COD chỉ chạy khi module tương ứng được triển khai.

## 5. Postman
Tạo Environment `ATL-LOCAL`; biến base URL cho từng service, IDs và token nếu có auth. Không lưu password/token thật trong collection commit. Export collection và environment mẫu không chứa secret.

## 6. Kiểm thử state machine
Test transition hợp lệ/không hợp lệ, cập nhật đồng thời, actor thiếu quyền, lịch sử không bị ghi đè, timestamp/reason đúng.

## 7. Tiêu chí nghiệm thu
- Test bắt buộc có kết quả Pass.
- Test Fail phải có issue/nguyên nhân.
- Không đánh dấu Pass nếu chưa so expected/actual.
- Build thành công.
- Không có record trùng do retry.
- Không có secret trong Git.
- Demo được luồng chính và ít nhất một ngoại lệ.

## 8. Mẫu kết quả
| Test ID | Ngày chạy | Commit | Actual | Pass/Fail | Evidence/Issue |
|---|---|---|---|---|---|
| TC-CUS-01 | YYYY-MM-DD | commit-id | Kết quả thực tế | Pending | Link ảnh/log |


---

# TÀI LIỆU: 09-FRONTEND-AND-DELIVERY.md

# 09 — Frontend và bàn giao

## 1. Các ứng dụng
### Admin Web
- Quản lý khách hàng, Shipping Request, Shipment/Parcel.
- Điều phối tài xế, xem tracking và xử lý giao thất bại/hoàn hàng.
- Quản lý Shop/Partner: duyệt, kích hoạt, tạm khóa, xem trạng thái tích hợp.
- Quản lý API credential: cấp/thu hồi/rotate; chỉ hiển thị secret một lần khi cấp.
- Quản lý webhook subscription, xem lịch sử gửi và hỗ trợ resend có kiểm soát.
- Dashboard vận hành và audit log.

### Driver App
- Đăng nhập tài xế.
- Xem danh sách pickup/delivery task được phân công.
- Xem thông tin kiện, người gửi/nhận và hướng dẫn giao.
- Cập nhật trạng thái theo state transition hợp lệ.
- Ghi nhận giao thành công/thất bại, lý do, ảnh/chữ ký/OTP theo phạm vi.
- Xem lịch sử nhiệm vụ.
- GPS realtime là phần mở rộng; MVP có thể chỉ lưu vị trí khi thao tác hoặc không dùng GPS.

### Shop Portal (khuyến nghị)
- Tài khoản người dùng Shop và phân quyền nội bộ.
- Xem `merchantId`, trạng thái tích hợp và hướng dẫn API.
- Quản lý webhook endpoint và subscription.
- Tạo/thu hồi/rotate API credential.
- Xem request/shipments thuộc Shop, trạng thái và lịch sử webhook.
- Tài liệu API và sandbox test.

Shop Portal không phải website bán hàng. Mỗi Shop vẫn có website/OMS riêng và gọi Partner API từ backend của họ.

### Shop Systems bên ngoài
- Mỗi Shop có thể là website bán hàng, ERP, OMS hoặc hệ thống tự xây.
- Shop gửi yêu cầu vận chuyển qua Partner API.
- Shop nhận Webhook và cập nhật hệ thống của chính họ.
- ATL không quản lý catalog, giỏ hàng, checkout hoặc trạng thái thanh toán đơn bán hàng.

## 2. Luồng người dùng chính
1. Shop được ATL phê duyệt và cấp credential.
2. Shop cấu hình webhook endpoint và xác minh kết nối.
3. Backend Shop tạo Shipping Request bằng Partner API.
4. ATL trả mã yêu cầu; sau khi duyệt/chuyển đổi, trả tracking number.
5. Dispatcher phân công tài xế.
6. Driver App cập nhật pickup/delivery.
7. ATL phát webhook đến Shop tương ứng.
8. Shop xác minh chữ ký, xử lý idempotent và cập nhật trạng thái giao vận.
9. Shop có thể tra cứu lại qua Partner API khi cần đối soát.

## 3. Công nghệ đề xuất
- Backend: Java 21, Spring Boot, Spring Data JPA, Validation.
- Admin/Shop Portal: React hoặc stack frontend nhóm đang sử dụng.
- Driver App: React Native + Expo.
- API testing: Postman.
- Realtime UI: SSE/WebSocket nếu cần; không thay thế Webhook giữa hệ thống.
- Bản đồ: tích hợp sau khi luồng phân công và cập nhật trạng thái ổn định.

## 4. Phạm vi bàn giao
- Source code và hướng dẫn chạy từng service/app.
- ERD riêng theo từng database/service.
- OpenAPI/Swagger hoặc tài liệu API.
- Postman collection cho internal API và Partner API.
- Webhook contract, mẫu chữ ký, retry policy và ví dụ receiver.
- Tài khoản/credential demo không chứa secret thật trong repository.
- Test cases về tenant isolation, authentication, idempotency, webhook retry và driver authorization.


---

# TÀI LIỆU: 10-DECISIONS.md

# 10 — Decision Log

| ID | Quyết định | Trạng thái | Ghi chú |
|---|---|---|---|
| ADR-001 | ATL là hệ thống logistics nội địa, không phải e-commerce platform | ĐÃ CHỐT | Không thêm catalog/cart/checkout vào lõi ATL |
| ADR-002 | Shipment có thể gồm một hoặc nhiều Parcel | ĐÃ CHỐT | Mỗi Parcel có tracking ID |
| ADR-003 | Một Shipping Request chuyển tối đa một Shipment ở baseline | ĐỀ XUẤT | Cần idempotency; split shipment chưa chốt |
| ADR-004 | Giữ Customer Service và Shipping Request Service đã khởi tạo | ĐÃ CHỐT | Ports 8081/8082; DB ownership độc lập |
| ADR-005 | ATL hỗ trợ nhiều Shop/Partner tích hợp độc lập (phương án B) | ĐÃ CHỐT | Mỗi Shop có merchantId, credential, webhook config riêng |
| ADR-006 | Shop Order ID tách biệt ATL request/shipment/tracking IDs | ĐÃ CHỐT | externalOrderId unique trong phạm vi merchant |
| ADR-007 | Partner API dùng merchant context lấy từ credential, không tin merchantId từ body | ĐÃ CHỐT | Tenant isolation ở backend |
| ADR-008 | Webhook dùng eventId, signature, retry và delivery log | ĐÃ CHỐT VỀ NGUYÊN TẮC | HMAC-SHA256 là đề xuất triển khai MVP |
| ADR-009 | Driver App là ứng dụng nghiệp vụ cho tài xế | ĐÃ CHỐT VỀ PHẠM VI | GPS realtime chưa bắt buộc |
| ADR-010 | Shop Portal quản lý tích hợp, không phải website bán hàng | ĐỀ XUẤT | Có thể để Admin vận hành hộ trong MVP |
| ADR-011 | Partner/Merchant và Webhook có thể là module chung trước khi tách service | ĐỀ XUẤT | Tránh quá nhiều service trong đồ án |
| ADR-012 | Dùng DB outbox + worker trước, chưa cần Kafka/RabbitMQ | ĐỀ XUẤT | Nâng cấp khi có nhu cầu |
| ADR-013 | API Gateway có thể bổ sung sau | CHƯA XÁC ĐỊNH | Không phải điều kiện để hoàn thành MVP |


---

# TÀI LIỆU: 11-CHANGELOG.md

# 11 — Change Log

## 2026-11-28
- Chốt phương án B: ATL là nền tảng logistics hỗ trợ nhiều Shop/Partner đăng ký tích hợp.
- Bổ sung phạm vi Partner onboarding, merchant identity, API credentials, Partner API, webhook subscription, webhook delivery/retry và tenant isolation.
- Làm rõ Shop Order ID là external reference; ATL vẫn sở hữu Shipping Request, Shipment, Parcel và tracking number.
- Bổ sung Driver App vào phạm vi ứng dụng vận hành.
- Làm rõ Shop Portal (quản lý tích hợp) khác với website bán hàng của Shop.
- Đề xuất Outbox + worker cho webhook; chưa yêu cầu Kafka/RabbitMQ trong MVP.
- Giữ nguyên hai Spring Boot service đã khởi tạo; các capability mới triển khai theo từng giai đoạn, không mặc định mỗi capability phải là một microservice độc lập.


---

# TÀI LIỆU: 12-MULTI-SHOP-INTEGRATION-ARCHITECTURE.md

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
