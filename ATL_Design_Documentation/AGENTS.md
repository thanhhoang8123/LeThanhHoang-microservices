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
