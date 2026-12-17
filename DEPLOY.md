# Hướng dẫn Triển khai Trực tuyến (Cloud Deployment)

Ứng dụng đã được cấu hình sẵn `Dockerfile` và `render.yaml` để triển khai lên **Render.com** (hoặc **Railway / Koyeb**) trong vòng 3–5 phút và nhận đường dẫn HTTPS công khai gửi giảng viên kiểm tra.

## Cách 1: Triển khai miễn phí lên Render.com (Khuyến nghị)
1. Đẩy thư mục `club-management/` lên một repository GitHub (public hoặc private).
2. Đăng nhập [https://render.com](https://render.com) bằng tài khoản GitHub.
3. Chọn **New +** -> **Web Service** -> chọn repository vừa tạo.
4. Nếu đặt code trong thư mục con `club-management`, điền **Root Directory**: `club-management`.
5. Chọn **Runtime**: `Docker` (Render tự đọc `Dockerfile`).
6. Chọn gói **Free**, thêm Environment Variable:
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - (Tùy chọn nếu gắn PostgreSQL của Render): `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
7. Nhấn **Create Web Service**. Sau khi build xong, Render sẽ cấp đường dẫn dạng `https://hutech-club-management.onrender.com`.

## Cách 2: Chạy bằng Docker Compose (VPS / Máy cá nhân)
```bash
docker compose up -d --build
```
Ứng dụng chạy kèm MySQL 8.0 tại cổng `8080`.
