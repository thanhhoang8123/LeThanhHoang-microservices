# 01 — Giai đoạn 1: Phân tích nghiệp vụ tổng thể

## 1. Mô hình doanh nghiệp
ATL là đơn vị giao nhận nội địa, phục vụ Shop/Partner kinh doanh online và khách hàng cá nhân gửi hàng trực tiếp. ATL nhận Shipping Request, kiểm tra điều kiện, tổ chức lấy hàng, phân loại/trung chuyển, giao cho Recipient và xử lý các trường hợp phát sinh.

### Chuỗi giá trị
1. Shop gửi yêu cầu vận chuyển hoặc khách hàng cá nhân cung cấp thông tin gửi/nhận và kiện.
2. Hệ thống xác định nguồn `SHOP`/`PERSONAL`, kiểm tra các tham chiếu tương ứng và ghi nhận Shipping Request cùng snapshot giao nhận.
3. Nhân viên/hệ thống kiểm tra dữ liệu và điều kiện.
4. ATL chấp nhận hoặc từ chối request.
5. Tổ chức lấy hàng, xác nhận kiện thực tế.
6. Sau khi đủ điều kiện, tạo Shipment/Parcel và tracking code theo quy trình riêng.
7. Điều phối lấy hàng, trung chuyển và giao hàng.
8. Ghi nhận kết quả giao; giao lại hoặc hoàn nếu thất bại.
9. Ghi nhận COD và đối soát nếu có.
10. Cung cấp tracking và báo cáo.

## 2. Nhóm khách hàng
- Cá nhân: gửi không thường xuyên, cần thao tác đơn giản.
- Shop/doanh nghiệp: có nhiều yêu cầu, cần lịch sử và tra cứu.
- Shop/đối tác có hợp đồng: có thể có bảng giá riêng [CHƯA XÁC ĐỊNH].
- Recipient: người nhận trong một request; có thể không có hồ sơ Customer hoặc tài khoản ATL.

Merchant và Customer là hai thực thể nghiệp vụ riêng. Customer có thể là Sender trong request này và Recipient trong request khác; vai trò Sender/Recipient thuộc từng request, không phải loại Customer cố định.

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
1. Mọi request cần thông tin Sender, Recipient, địa chỉ lấy/giao và kiện dự kiến; lưu snapshot giao nhận.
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
15. Request nguồn `SHOP` phải có `merchantId`; `externalOrderId` có thể có hoặc null. Sender thường lấy từ Merchant và địa chỉ lấy hàng; Recipient có thể chưa có hồ sơ Customer.
16. Request nguồn `PERSONAL` phải có `senderCustomerId`, không có `merchantId` và không có `externalOrderId`.
17. `recipientCustomerId` là tùy chọn. Nếu không có, vẫn lưu Recipient bằng snapshot tên, điện thoại và địa chỉ.
18. `Customer` và `Merchant` không được gộp Entity; ID tham chiếu giữa service không tạo FK xuyên database.
19. Tạo Shipping Request không tự tạo Shipment hoặc Tracking Number; các ID này chỉ xuất hiện khi nghiệp vụ Shipment được thực hiện.

## 7. Dữ liệu nhạy cảm
Tên, điện thoại, địa chỉ là dữ liệu cá nhân; COD/lịch sử thu hộ là dữ liệu tài chính nghiệp vụ. Tracking công khai chỉ trả thông tin tối thiểu. Hành động quản trị và cập nhật quan trọng cần audit.

## 8. KPI đề xuất
Số request; tỷ lệ accept/reject; tỷ lệ pickup thành công; tỷ lệ giao lần đầu; tỷ lệ giao thất bại/hoàn; thời gian từ tiếp nhận đến giao; COD phải thu/đã thu/chưa đối soát. Công thức và mục tiêu [CHƯA XÁC ĐỊNH].

## 9. Đầu ra giai đoạn
Stakeholder/actor; chuỗi giá trị; phạm vi; business rules; danh sách câu hỏi mở.
