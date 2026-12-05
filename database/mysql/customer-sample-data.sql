-- Synthetic local/demo records only. This script is not run automatically.
-- Run against customer_db after the Customer Service schema has been created.

INSERT INTO customers (customer_code, customer_type, full_name, business_name, phone, email, tax_code, status, created_at, updated_at)
SELECT 'ATL-SAMPLE-001', 'INDIVIDUAL', 'Nguyen An Minh', NULL, '0900000001', 'minh.001@example.test', NULL, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customers WHERE customer_code = 'ATL-SAMPLE-001');

INSERT INTO customers (customer_code, customer_type, full_name, business_name, phone, email, tax_code, status, created_at, updated_at)
SELECT 'ATL-SAMPLE-002', 'INDIVIDUAL', 'Tran Bao Chau', NULL, '0900000002', 'chau.002@example.test', NULL, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customers WHERE customer_code = 'ATL-SAMPLE-002');

INSERT INTO customers (customer_code, customer_type, full_name, business_name, phone, email, tax_code, status, created_at, updated_at)
SELECT 'ATL-SAMPLE-003', 'INDIVIDUAL', 'Le Gia Huy', NULL, '0900000003', 'huy.003@example.test', NULL, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customers WHERE customer_code = 'ATL-SAMPLE-003');

INSERT INTO customers (customer_code, customer_type, full_name, business_name, phone, email, tax_code, status, created_at, updated_at)
SELECT 'ATL-SAMPLE-004', 'INDIVIDUAL', 'Pham Khanh Linh', NULL, '0900000004', 'linh.004@example.test', NULL, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customers WHERE customer_code = 'ATL-SAMPLE-004');

INSERT INTO customers (customer_code, customer_type, full_name, business_name, phone, email, tax_code, status, created_at, updated_at)
SELECT 'ATL-SAMPLE-005', 'INDIVIDUAL', 'Vo Duc Khang', NULL, '0900000005', 'khang.005@example.test', NULL, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customers WHERE customer_code = 'ATL-SAMPLE-005');

INSERT INTO customer_addresses (customer_id, recipient_name, phone, province, district, ward, address_line, address_type, is_default, is_active, created_at, updated_at)
SELECT c.id, 'Nguyen An Minh', '0900000001', 'TP. Ho Chi Minh', 'Quan 1', 'Ben Nghe', '12 Duong So 1', 'PICKUP', TRUE, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM customers c WHERE c.customer_code = 'ATL-SAMPLE-001'
AND NOT EXISTS (SELECT 1 FROM customer_addresses a WHERE a.customer_id = c.id AND a.address_line = '12 Duong So 1');

INSERT INTO customer_addresses (customer_id, recipient_name, phone, province, district, ward, address_line, address_type, is_default, is_active, created_at, updated_at)
SELECT c.id, 'Tran Bao Chau', '0900000002', 'Ha Noi', 'Quan Ba Dinh', 'Phuc Xa', '25 Pho Moi', 'PICKUP', TRUE, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM customers c WHERE c.customer_code = 'ATL-SAMPLE-002'
AND NOT EXISTS (SELECT 1 FROM customer_addresses a WHERE a.customer_id = c.id AND a.address_line = '25 Pho Moi');

INSERT INTO customer_addresses (customer_id, recipient_name, phone, province, district, ward, address_line, address_type, is_default, is_active, created_at, updated_at)
SELECT c.id, 'Le Gia Huy', '0900000003', 'Da Nang', 'Quan Hai Chau', 'Thach Thang', '38 Duong Bien', 'PICKUP', TRUE, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM customers c WHERE c.customer_code = 'ATL-SAMPLE-003'
AND NOT EXISTS (SELECT 1 FROM customer_addresses a WHERE a.customer_id = c.id AND a.address_line = '38 Duong Bien');

INSERT INTO customer_addresses (customer_id, recipient_name, phone, province, district, ward, address_line, address_type, is_default, is_active, created_at, updated_at)
SELECT c.id, 'Pham Khanh Linh', '0900000004', 'Can Tho', 'Quan Ninh Kieu', 'An Hoa', '9 Hem Song', 'PICKUP', TRUE, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM customers c WHERE c.customer_code = 'ATL-SAMPLE-004'
AND NOT EXISTS (SELECT 1 FROM customer_addresses a WHERE a.customer_id = c.id AND a.address_line = '9 Hem Song');

INSERT INTO customer_addresses (customer_id, recipient_name, phone, province, district, ward, address_line, address_type, is_default, is_active, created_at, updated_at)
SELECT c.id, 'Vo Duc Khang', '0900000005', 'Hai Phong', 'Quan Le Chan', 'An Bien', '44 Pho Cang', 'PICKUP', TRUE, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM customers c WHERE c.customer_code = 'ATL-SAMPLE-005'
AND NOT EXISTS (SELECT 1 FROM customer_addresses a WHERE a.customer_id = c.id AND a.address_line = '44 Pho Cang');
