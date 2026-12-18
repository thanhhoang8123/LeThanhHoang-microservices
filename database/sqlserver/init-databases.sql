-- Chạy trong SSMS hoặc sqlcmd bằng tài khoản có quyền tạo database.
USE master;
GO
IF DB_ID(N'shipping_request_db') IS NULL
    CREATE DATABASE shipping_request_db;
GO
IF DB_ID(N'shipment_db') IS NULL
    CREATE DATABASE shipment_db;
GO
