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
