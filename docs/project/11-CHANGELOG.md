# 11 — Change Log

## 2026-12-05 — Lab 03 hoàn thiện dữ liệu mẫu và thao tác xóa nháp
- DELETE Admin Shipping Request chỉ xóa request `DRAFT` chưa có Shipment; Parcel bị xóa theo quan hệ cascade. Trạng thái khác trả HTTP 409.
- Bổ sung script Customer/địa chỉ synthetic có thể chạy lặp và `.env.example` cho credential DB; cấu hình datasource đọc username/password từ biến môi trường.
- Cập nhật hướng dẫn frontend và test case tương ứng. Không thay đổi schema database.

## 2026-11-28
- Chốt phương án B: ATL là nền tảng logistics hỗ trợ nhiều Shop/Partner đăng ký tích hợp.
- Bổ sung phạm vi Partner onboarding, merchant identity, API credentials, Partner API, webhook subscription, webhook delivery/retry và tenant isolation.
- Làm rõ Shop Order ID là external reference; ATL vẫn sở hữu Shipping Request, Shipment, Parcel và tracking number.
- Bổ sung Driver App vào phạm vi ứng dụng vận hành.
- Làm rõ Shop Portal (quản lý tích hợp) khác với website bán hàng của Shop.
- Đề xuất Outbox + worker cho webhook; chưa yêu cầu Kafka/RabbitMQ trong MVP.
- Giữ nguyên hai Spring Boot service đã khởi tạo; các capability mới triển khai theo từng giai đoạn, không mặc định mỗi capability phải là một microservice độc lập.

## 2026-12-04
- Chốt phương án C: ATL phục vụ cả Shop/Partner kinh doanh online và khách hàng cá nhân gửi hàng trực tiếp.
- Phân biệt nguồn Shipping Request `SHOP`/`PERSONAL`, Merchant, Customer, Sender và Recipient; Recipient không bắt buộc có tài khoản.
- Quy định các trường `merchantId`, `senderCustomerId`, `recipientCustomerId` và `externalOrderId` theo từng nguồn; lưu snapshot giao nhận, không tạo FK xuyên database.
- Làm rõ tạo Shipping Request không tự tạo Shipment hoặc Tracking Number.
- Giữ lịch sử phương án B và các quyết định tích hợp Shop; phạm vi Shop-only được ADR-014 thay thế, không xóa ADR cũ.
- Xác nhận không triển khai toàn bộ Merchant API, API Credential và Webhook trong Lab 03.

## 2026-12-04 — ADR-015
- Chốt Merchant module thuộc Shipping Request Service, dùng `shipping_request_db` với `merchants` và `merchant_addresses`; chưa tạo service riêng.
- Chốt Lab 03 Client chưa đăng nhập, chỉ tạo request và hiển thị kết quả vừa tạo; không mở tra cứu request cá nhân theo ID đoán được. OTP là định hướng tương lai; Admin cần xác thực trước production.
- Chốt Sender PERSONAL phải tham chiếu Customer tồn tại và ACTIVE; Recipient ID tùy chọn, nếu có phải tồn tại (404 nếu không), nhưng Customer INACTIVE vẫn có thể là Recipient.
- Chốt Sender SHOP mặc định không có `senderCustomerId`; lấy thông tin từ Merchant/địa chỉ Shop và lưu snapshot.
- Giữ `customer_type`, `business_name`, `tax_code` hiện tại trong khi rà soát; không xóa dữ liệu nếu chưa có kế hoạch migration an toàn.
- Không thay đổi source code, database hoặc migration.

## 2026-12-04 — Lab 03 Backend giai đoạn 1
- Thêm RestClient cho Shipping Request Service, đọc URL Customer Service từ `services.customer.url` và cấu hình timeout kết nối/đọc.
- Xác minh Customer Sender tồn tại và `ACTIVE` trước khi lưu; ánh xạ không tồn tại thành 404, inactive thành 409, lỗi kết nối/timeout thành 503 và lỗi/phản hồi phụ thuộc không hợp lệ thành 502.
- Bổ sung test cho tích hợp RestClient và bảo đảm không lưu Shipping Request khi xác minh bắt buộc thất bại.
- Không thay đổi Customer Service, database, schema, migration, API Merchant, Webhook hoặc UI. Hợp đồng hiện tại vẫn dùng `customerId`; việc chuyển sang `sourceType`/`senderCustomerId`, luồng SHOP và snapshot từ hồ sơ Customer còn ngoài giai đoạn này.

## 2026-12-04 — Tách Client/Admin API cho Lab 03
- Client giữ duy nhất POST tạo request và hiển thị response ngay; GET/list/detail ở namespace Client không còn được map.
- Chuyển Admin CRUD sang `/api/v1/admin/**`, chỉ đăng ký khi bật profile `admin-demo`. Ghi rõ profile này không có authentication/authorization và chỉ an toàn cho demo local, không public Internet.
- Bổ sung kiểm thử HTTP trực tiếp cho Client read bị chặn và Admin route theo profile.
- Thêm allowlist hẹp cho `docs/project/*.md`; giữ `docs/labs` và các thư mục `docs` khác bị ignore.

## 2026-12-04 — Lab 03 Frontend Client
- Tạo Client React/Vite/Axios để gửi duy nhất `POST /api/v1/shipping-requests`, hiển thị validation/API error và response tức thời; không tra cứu request hoặc lưu lịch sử vào browser storage.
- Cấu hình CORS theo một origin phát triển cụ thể, chỉ cho phép POST và không dùng credentials; bổ sung kiểm thử preflight cho origin/method được phép và các trường hợp bị chặn.
- Bổ sung hướng dẫn chạy Client và cập nhật đặc tả Frontend liên quan.

## 2026-12-04 — Lab 03 Admin Demo UI
- Bổ sung điều hướng và layout Client/Admin dùng chung trong frontend hiện tại.
- Bổ sung Admin demo cho danh sách, chi tiết, tạo/sửa Customer và địa chỉ, Shipping Request, xử lý trạng thái request, và thêm/sửa/xóa Parcel theo API hiện có.
- Bổ sung Axios client Customer Service và CORS tập trung cho Customer Service/Shipping Request Admin namespace theo `CLIENT_CORS_ORIGIN`; không bật credentials.
- Ghi rõ Admin API chưa có authentication/authorization và chỉ dùng local với profile `admin-demo`.

## 2026-12-05 — Frontend structure alignment
- Gom Vite app Client/Admin tại `frontend/` theo cấu trúc minh họa Lab 03.
- Tách page Client, route module, navigation helper và API service theo bounded context để dễ mở rộng/tái sử dụng.
