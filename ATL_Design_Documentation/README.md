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
