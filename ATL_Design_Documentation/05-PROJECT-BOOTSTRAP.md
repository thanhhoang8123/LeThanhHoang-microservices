# 05 — Giai đoạn 5: Khởi tạo dự án Spring Boot

## 1. Cấu trúc repository
```text
LeThanhHoang-microservices/
├── AGENTS.md
├── README.md
├── docs/
├── backend/
│   ├── customer-service/
│   │   ├── pom.xml
│   │   └── src/
│   └── shipping-request-service/
│       ├── pom.xml
│       └── src/
├── frontend/
│   ├── admin/
│   └── client/
└── .gitignore
```
`.env` nằm local cạnh project service theo cách cấu hình được chọn; không commit.

## 2. Setup đã biết
| Service | Port | DB | Package |
|---|---:|---|---|
| customer-service | 8081 | MySQL `customer_db` | `com.atl.customerservice` |
| shipping-request-service | 8082 | SQL Server `shipping_request_db` | `com.atl.shippingrequestservice` |

Java 21/Spring Boot 4.2.0 đã được ghi nhận; kiểm tra `pom.xml` và `java -version` trước khi sửa.

## 3. Dependency
Theo Lab 02: Spring Web, Spring Data JPA, Validation và JDBC driver đúng DB. `spring-dotenv` nếu sử dụng `.env`. Không tự thêm Security/JWT, Redis, Kafka, Gateway hoặc thư viện lớn khi chưa được duyệt.

## 4. application.properties mẫu
### Customer
```properties
spring.application.name=customer-service
server.port=8081
spring.datasource.url=jdbc:mysql://localhost:3306/customer_db
spring.datasource.username=root
spring.datasource.password=${MYSQL_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```
Kiểm tra port MySQL thực tế trong Laragon.

### Shipping Request
```properties
spring.application.name=shipping-request-service
server.port=8082
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=shipping_request_db;encrypt=true;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=${SQLSERVER_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```
TCP/IP và port SQL Server phải đúng. `trustServerCertificate=true` chỉ phù hợp môi trường local học tập.

## 5. Secret/environment
- Không hard-code hoặc commit password.
- Không gửi password qua chat/ảnh/log.
- `.env` loader phụ thuộc thư viện, version và working directory.
- Cách kiểm tra độc lập bằng PowerShell:
```powershell
$env:SQLSERVER_PASSWORD = Read-Host "Nhap mat khau SQL Server"
.\mvnw.cmd spring-boot:run
```
Nếu PowerShell env chạy nhưng `.env` không chạy, vấn đề nằm ở cơ chế load `.env`; không vội sửa URL/port/credential.
- `.gitignore` tối thiểu:
```gitignore
**/target/
**/.env
**/.env.*
!.env.example
.idea/
.vscode/
*.log
```

## 6. Build/run
Chạy tại thư mục service:
```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```
Tiêu chí: BUILD SUCCESS; Spring Boot start; Hikari kết nối DB; Hibernate khởi tạo schema; port không xung đột; mỗi service chạy độc lập.

## 7. Git
Một Git repository tại root. Branch đề xuất: `main`, `develop`, `feature/<service>-<feature>`, `fix/<issue>`. Commit message ví dụ `feat(customer): add customer entity`. Không commit `.env`, secret, `target/` hoặc dữ liệu cá nhân thật.
