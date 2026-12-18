-- Dữ liệu mẫu synthetic cho dispatch_db (MySQL) — chạy sau khi dispatch-service đã khởi tạo bảng drivers.
USE dispatch_db;

INSERT INTO drivers (driver_code, full_name, phone, vehicle_plate, zone, status, created_at, updated_at)
VALUES
  ('DRV-10001', 'Nguyễn Văn Minh', '0909111222', '59X1-123.45', 'Quận 1 - TP.HCM', 'AVAILABLE', UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  ('DRV-10002', 'Trần Quốc Bảo', '0909222333', '59C2-678.90', 'Quận 3 - TP.HCM', 'AVAILABLE', UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  ('DRV-10003', 'Lê Hoàng Nam', '0909333444', '43D1-456.78', 'Hải Châu - Đà Nẵng', 'OFFLINE', UTC_TIMESTAMP(), UTC_TIMESTAMP())
ON DUPLICATE KEY UPDATE
  full_name = VALUES(full_name),
  vehicle_plate = VALUES(vehicle_plate),
  zone = VALUES(zone),
  updated_at = UTC_TIMESTAMP();
