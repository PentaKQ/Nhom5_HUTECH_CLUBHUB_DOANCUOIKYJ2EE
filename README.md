# Hệ thống Quản lý Câu lạc bộ Sinh viên HUTECH (HUTECH ClubHub)

Đồ án học phần **Phát triển Ứng dụng với J2EE (COS141)** — Trường Đại học Công nghệ TP. HCM (HUTECH).

## Thành viên Nhóm 05
| MSSV | Họ và tên |
|---|---|
| 2410060293 | Đặng Hoàng Khải |
| 2410060296 | Trần Quý Khang |
| 2410060258 | Tống Gia Khánh |

**Giảng viên hướng dẫn:** ThS. Trịnh Đồng Thạch Trúc

## Công nghệ sử dụng
- **Backend:** Java 21, Spring Boot 3.5.7, Spring Web MVC, Spring Data JPA (Hibernate), Spring Security 6, Jakarta Bean Validation
- **Frontend:** Thymeleaf, Bootstrap 5.3, Bootstrap Icons, Chart.js 4
- **Cơ sở dữ liệu:** H2 Database (chế độ MySQL persistent mặc định khi chạy demo), MySQL 8.0 (`--spring.profiles.active=mysql`), PostgreSQL (`prod` profile)
- **Kiểm thử & Đóng gói:** JUnit 5, Mockito, Spring Boot Test (`MockMvc`), Maven Wrapper, Docker & Docker Compose

## Chạy ứng dụng nhanh trên máy cục bộ

```bash
cd club-management
.\mvnw.cmd spring-boot:run
```
Hoặc chạy từ Fat JAR đã đóng gói:
```bash
.\mvnw.cmd clean package -DskipTests
java -jar target/club-management-1.0.0.jar
```
Truy cập trình duyệt tại: `http://localhost:8080`

### Chạy với MySQL 8.0
1. Tạo database `hutech_club_db` (hoặc chạy `sql/schema_mysql.sql`).
2. Chạy lệnh:
```bash
java -jar target/club-management-1.0.0.jar --spring.profiles.active=mysql
```
Hoặc chạy bằng Docker Compose:
```bash
docker compose up --build
```

## Tài khoản kiểm thử mặc định
| Vai trò | Email / MSSV | Mật khẩu |
|---|---|---|
| Admin (Phòng CTSV) | `admin@hutech.edu.vn` | `Admin@123` |
| Chủ nhiệm CLB IT | `khai.dh@hutech.edu.vn` / `2410060293` | `Leader@123` |
| Chủ nhiệm CLB Khởi nghiệp | `khang.tq@hutech.edu.vn` / `2410060296` | `Leader@123` |
| Chủ nhiệm CLB Media | `khanh.tg@hutech.edu.vn` / `2410060258` | `Leader@123` |
| Sinh viên | `sinhvien@hutech.edu.vn` / `2410060888` | `Student@123` |
