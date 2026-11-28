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
