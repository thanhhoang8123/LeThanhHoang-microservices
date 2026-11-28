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
