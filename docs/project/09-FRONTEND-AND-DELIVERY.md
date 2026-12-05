# 09 — Frontend và bàn giao

## 1. Các ứng dụng
### Client cá nhân
- Tạo Shipping Request nguồn `PERSONAL` từ hồ sơ Customer của Sender.
- Nhập/chọn Recipient và địa chỉ giao; Recipient không cần có tài khoản ATL.
- Hiển thị kết quả của Shipping Request vừa tạo; không cung cấp lịch sử/tra cứu request cho Client chưa xác thực.
- Không hiển thị `shipmentId`/tracking number trước khi Shipment thực sự được tạo.
- Chỉ gọi `POST /api/v1/shipping-requests`; giữ response trong UI hiện tại, không gọi GET/list/detail để đọc lại request.

### Lab 03 Client hiện tại
- Client và Admin dùng chung React/Vite app tại `frontend/`; Client page nằm trong `src/pages/client`, Admin page trong `src/pages/admin`, route tập trung tại `src/routes/AppRoutes.jsx`, API tách theo module trong `src/services`.
- Biểu mẫu Client dùng đúng `CreateShippingRequestDto` và `ParcelLineRequest` hiện có.
- Người gửi nhập mã Customer; backend xác minh hồ sơ tồn tại và `ACTIVE`. Người nhận chỉ cần thông tin snapshot, không bắt buộc có tài khoản.
- Hiển thị loading, lỗi validation/API và response tức thời từ POST; không lưu danh sách request trong browser storage.
- Development CORS chỉ cho phép origin `CLIENT_CORS_ORIGIN` (mặc định `http://localhost:5173`) gọi POST `/api/v1/shipping-requests`; không bật credentials.

### Lab 03 Admin demo hiện tại
- Frontend dùng chung Vite app, có điều hướng `/admin` (Shipping Requests), `/admin/customers` (Customer) và Client tại `/`.
- Admin demo gọi các CRUD/state-transition API hiện có; có tìm kiếm, phân trang, xem chi tiết, tạo/sửa Customer và địa chỉ, Shipping Request và Parcel. DRAFT request chưa có Shipment có thao tác xóa cứng riêng; request đã gửi dùng thao tác hủy và không bị xóa.
- Customer Service bật CORS tập trung theo `CLIENT_CORS_ORIGIN` và các method CRUD; Shipping Request Service cho phép Client POST và Admin demo gọi namespace `/api/v1/admin/**`. Cả hai không bật credentials.
- Admin API vẫn không có authentication/authorization. Chỉ chạy local cùng Spring profile `admin-demo`; không public.

### Admin Web
- Quản lý khách hàng, Shipping Request, Shipment/Parcel.
- Quản lý hồ sơ Merchant/địa chỉ Shop riêng với Customer; phân biệt request `SHOP` và `PERSONAL`.
- Điều phối tài xế, xem tracking và xử lý giao thất bại/hoàn hàng.
- Quản lý Shop/Partner: duyệt, kích hoạt, tạm khóa, xem trạng thái tích hợp.
- Quản lý API credential: cấp/thu hồi/rotate; chỉ hiển thị secret một lần khi cấp.
- Quản lý webhook subscription, xem lịch sử gửi và hỗ trợ resend có kiểm soát.
- Dashboard vận hành và audit log.
- Trong Lab 03, gọi các CRUD route dưới `/api/v1/admin/**` khi backend chạy profile `admin-demo`; đây là API demo chưa có authentication/authorization, chỉ dùng local và không an toàn khi public.

### Driver App
- Đăng nhập tài xế.
- Xem danh sách pickup/delivery task được phân công.
- Xem thông tin kiện, người gửi/nhận và hướng dẫn giao.
- Cập nhật trạng thái theo state transition hợp lệ.
- Ghi nhận giao thành công/thất bại, lý do, ảnh/chữ ký/OTP theo phạm vi.
- Xem lịch sử nhiệm vụ.
- GPS realtime là phần mở rộng; MVP có thể chỉ lưu vị trí khi thao tác hoặc không dùng GPS.

### Shop Portal (tùy giai đoạn)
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
### Khách hàng cá nhân
1. Customer tạo Shipping Request trực tiếp qua Client.
2. ATL xác minh Sender Customer, lưu snapshot Sender/Recipient và kiện dự kiến.
3. Recipient có thể không có Customer account.
4. Request được tiếp nhận/duyệt; Shipment và tracking chỉ được tạo ở quy trình sau.

### Shop/Partner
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
- Client/Admin/Shop Portal: React hoặc stack frontend nhóm đang sử dụng.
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
