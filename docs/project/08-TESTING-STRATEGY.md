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
| TC-SR-01 | Request PERSONAL hợp lệ, sender customer tồn tại | Lưu request với `sourceType=PERSONAL`, không có merchant/external order ID |
| TC-SR-02 | Sender Customer không tồn tại | HTTP 404; không tạo request |
| TC-SR-12 | Sender Customer INACTIVE | HTTP 409; không tạo request |
| TC-SR-03 | Thiếu receiver phone/address | Validation fail |
| TC-SR-04 | COD âm | Validation fail |
| TC-SR-05 | Submit lặp | Không tạo dữ liệu bất hợp lệ |
| TC-SR-06 | Reject không có lý do | Business/validation error |
| TC-SR-07 | Hủy request đã convert | Bị từ chối |
| TC-INT-01 | Customer Service unavailable/timeout | HTTP 503; không lưu request |
| TC-INT-03 | Customer Service trả lỗi HTTP hoặc response không hợp lệ | HTTP 502; không lưu request |
| TC-INT-02 | Retry convert cùng key | Không tạo Shipment trùng |
| TC-API-01 | Gọi trực tiếp GET collection bằng Client profile | HTTP 405; không trả Shipping Request |
| TC-API-02 | Gọi trực tiếp GET detail theo ID bằng Client profile | HTTP 404; không trả Shipping Request |
| TC-API-03 | Gọi Admin GET khi không bật `admin-demo` | HTTP 404 |
| TC-API-04 | Gọi Admin CRUD khi bật `admin-demo` | Route hoạt động không authentication; chỉ dùng local demo, không an toàn khi public |
| TC-API-05 | DELETE Shipping Request ở trạng thái DRAFT, chưa có Shipment | Xóa request và parcel cascade, HTTP 204 |
| TC-API-06 | DELETE Shipping Request đã SUBMITTED/ACCEPTED hoặc có Shipment | HTTP 409; dữ liệu được giữ lại |
| TC-SR-08 | Request SHOP có merchant context, externalOrderId null | Lưu request nguồn SHOP hợp lệ |
| TC-SR-09 | Request PERSONAL thiếu senderCustomerId hoặc có merchantId/externalOrderId | Validation/business rule fail; không lưu |
| TC-SR-10 | Recipient không có Customer ID | Request vẫn hợp lệ nếu có snapshot Recipient |
| TC-SR-11 | Recipient Customer ID không tồn tại | 404; không lưu request |
| TC-DEL-01 | Giao thất bại | Attempt FAILED, không Delivered |
| TC-DEL-02 | Giao thành công | Có bàn giao/event |
| TC-COD-01 | Delivered nhưng COD chưa settle | Delivered, COD chưa settled |

Test delivery/COD chỉ chạy khi module tương ứng được triển khai.

Backend RestClient giai đoạn 1 có test unit cho response Customer ACTIVE, 404, lỗi kết nối, lỗi server và response sai ID; service test xác nhận Customer không tồn tại, INACTIVE hoặc service unavailable đều không gọi lưu Shipping Request.

API separation có MockMvc tests gọi trực tiếp endpoint: Client POST trả response vừa tạo; các GET Client bị chặn; Admin routes chỉ xuất hiện với profile `admin-demo`. Các test xác nhận route demo hoạt động không đồng nghĩa xác nhận Admin API an toàn—API này hiện không có authentication/authorization.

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
