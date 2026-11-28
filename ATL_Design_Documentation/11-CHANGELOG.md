# 11 — Change Log

## 2026-11-28
- Chốt phương án B: ATL là nền tảng logistics hỗ trợ nhiều Shop/Partner đăng ký tích hợp.
- Bổ sung phạm vi Partner onboarding, merchant identity, API credentials, Partner API, webhook subscription, webhook delivery/retry và tenant isolation.
- Làm rõ Shop Order ID là external reference; ATL vẫn sở hữu Shipping Request, Shipment, Parcel và tracking number.
- Bổ sung Driver App vào phạm vi ứng dụng vận hành.
- Làm rõ Shop Portal (quản lý tích hợp) khác với website bán hàng của Shop.
- Đề xuất Outbox + worker cho webhook; chưa yêu cầu Kafka/RabbitMQ trong MVP.
- Giữ nguyên hai Spring Boot service đã khởi tạo; các capability mới triển khai theo từng giai đoạn, không mặc định mỗi capability phải là một microservice độc lập.
