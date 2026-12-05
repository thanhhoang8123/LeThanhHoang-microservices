# 02 — Giai đoạn 2: Phân tích chức năng và quy trình nghiệp vụ

## 1. Nguyên tắc
Admin/Client là nhóm giao diện/chức năng, không phải tên Microservice. Nhân viên tiếp nhận, điều phối, kho và tài xế có thể dùng chung Staff Portal với quyền khác nhau.

## 2. Client
- Lab 03 chưa yêu cầu đăng nhập cá nhân; xác minh người gửi bằng số điện thoại/OTP là định hướng tương lai.
- Tạo Shipping Request nguồn `PERSONAL` bằng hồ sơ Customer của Sender: người nhận, địa chỉ, kiện, COD/ghi chú.
- Hiển thị kết quả của request vừa tạo; không cung cấp danh sách/lịch sử/GET theo ID cho Client chưa xác thực.
- Backend mặc định chỉ mở `POST /api/v1/shipping-requests`; Client dùng response trả về ngay, không đọc lại request qua API.
- Recipient không bắt buộc có tài khoản ATL.
- Lịch sử, cập nhật/hủy request, phí dự kiến và tra cứu Shipment/Parcel là chức năng tương lai, cần xác thực/quyền truy cập và phạm vi riêng.

## 3. Admin
- Quản lý tài khoản khách hàng/nhân viên.
- Quản lý role/permission.
- Quản lý danh mục dịch vụ, loại hàng, khu vực, hub nếu cần.
- Quản lý cấu hình.
- Xem dashboard/báo cáo.
- Xem audit log.
Admin không mặc định được sửa mọi trạng thái hoặc số liệu COD mà không có audit.

CRUD Admin của Lab 03 được giữ trong API demo riêng, bật bằng Spring profile `admin-demo`. API này chưa có authentication/authorization và chỉ dùng trong môi trường học tập local; không bật khi triển khai Internet.

## 4. Nhân viên nội bộ
**Intake Staff:** xem request mới; kiểm tra; accept/reject có lý do; xác nhận thông tin; khởi tạo chuyển đổi Shipment.

**Dispatcher:** xem việc cần lấy/giao; phân công tài xế; theo dõi; điều chỉnh phân công có audit.

**Warehouse Staff:** xác nhận Parcel đến/rời hub; ghi nhận thiếu/hỏng/sai mã.

**Driver:** xem nhiệm vụ; xác nhận pickup; cập nhật kết quả delivery; ghi lý do thất bại; ghi COD thực thu nếu có.

**Operations Manager:** dashboard, báo cáo, tra cứu sự cố.

## 5. Quy trình
### P-01 Tiếp nhận request
Có hai nguồn tạo request:

- **PERSONAL:** Customer cá nhân là Sender; request có `senderCustomerId`, không có `merchantId` và `externalOrderId`.
- **SHOP:** Shop gửi request; `merchantId` lấy từ credential/context đã xác thực, `externalOrderId` tùy chọn. Sender thường theo Merchant/địa chỉ lấy hàng.

Quy trình chung:
1. Client cá nhân hoặc hệ thống Shop gửi thông tin request, kiện và Recipient.
2. Shipping Request Service kiểm tra nguồn và các trường bắt buộc theo nguồn; nếu có Customer ID thì xác minh qua Customer Service API, không truy cập DB của service đó.
3. Lưu request cùng snapshot tên, điện thoại và địa chỉ Sender/Recipient, trạng thái chờ xử lý.
4. Intake Staff kiểm tra.
5. Accept hoặc reject; reject bắt buộc có lý do.
6. Chỉ quy trình tiếp theo mới tạo Shipment; tạo request không tự sinh Shipment hoặc Tracking Number.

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
| UC-03 | Tạo Shipping Request nguồn PERSONAL hoặc SHOP | Customer / Shop | Shipping Request |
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
Request thiếu/sai dữ liệu; sourceType không khớp merchant/customer IDs; customer không tồn tại; gửi lặp; request đã hủy/từ chối nhưng vẫn chuyển; hai nhân viên cùng duyệt; không lấy được hàng; kiện thiếu/hỏng/sai mã; không liên lạc được Recipient chưa có tài khoản; người nhận từ chối; COD thiếu/thừa; service phụ thuộc timeout; cập nhật sự kiện cũ; truy cập trái quyền. Mỗi lỗi cần error code, message, log và hướng xử lý.

## 8. State transition
Chỉ cho phép transition hợp lệ; kiểm tra trạng thái trước update; lưu actor/time/reason; không xóa tracking event; sửa sai bằng bản ghi điều chỉnh/audit. Enum chi tiết chốt ở giai đoạn 4.

## 9. MVP
Ưu tiên Customer + Address, Shipping Request, duyệt request, Shipment/Parcel tối thiểu, tracking cơ bản, phân công/giao đơn giản, COD ghi nhận, tra cứu và dashboard đơn giản.
