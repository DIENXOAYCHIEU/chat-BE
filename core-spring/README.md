# Cấu hình Core Spring (`core-spring`)

Dự án sử dụng **Biến môi trường (Environment Variables)** để quản lý thông tin nhạy cảm và chuyển đổi linh hoạt giữa môi trường phát triển (`local`) và triển khai (`prod` / Docker). Danh sách đầy đủ các biến môi trường dùng chung cho toàn hệ thống nằm tại [`.env.example`](../.env.example).

## 1. Biến môi trường chính

| Biến môi trường | Giá trị mặc định (`example.application.properties`) | Mô tả |
| :--- | :--- | :--- |
| `DB_HOST` | `localhost` (`mysql` trong Docker) | Host của MySQL. |
| `DB_PORT` | `3306` | Cổng kết nối MySQL. |
| `DB_NAME` | `chat_db` | Tên cơ sở dữ liệu MySQL (cũng hỗ trợ `DB`). |
| `DB_USERNAME` | `root` | Tên đăng nhập MySQL. |
| `DB_PASSWORD` | `123456` | Mật khẩu đăng nhập MySQL. |
| `REDIS_HOST` | `localhost` (`redis` trong Docker) | Host của Redis. |
| `REDIS_PORT` | `6379` | Cổng kết nối Redis. |
| `JWT_SECRET` | *(khóa mẫu >= 256-bit)* | Chuỗi bí mật ký JWT (bắt buộc giống nhau giữa Spring và Go; **đổi** khi lên `prod`). |
| `JWT_EXPIRATION` | `15m` | Thời gian hết hạn Access Token. |
| `JWT_REFRESH_EXPIRATION` | `7d` | Thời gian hết hạn Refresh Token. |
| `APP_ENV` | `local` | Môi trường chạy (`local`, `ngrok` hoặc `prod`). |
| `APP_ALLOWED_ORIGINS` | `http://localhost:5173,...` | Danh sách origin được phép CORS (cách nhau bởi dấu phẩy). |
| `APP_REALTIME_SPRING_WS_ENABLED` | `true` (`false` trong Docker) | Bật/tắt STOMP WebSocket nội bộ trên Spring Boot. |
| `APP_REALTIME_GO_BROKER_ENABLED` | `false` (`true` trong Docker) | Bật/tắt cầu nối Redis giao tiếp với `realtime-go`. |

---

## 2. Hướng dẫn thiết lập nhanh

### Chạy riêng lẻ tại máy cá nhân (Local)

1. Tạo cơ sở dữ liệu trống trong MySQL (ví dụ: `CREATE DATABASE chat_db;`).
2. Sao chép `core-spring/src/main/resources/example.application.properties` thành `application.properties` (file này đã được `.gitignore` loại trừ) hoặc truyền biến môi trường từ IDE / `.env`.
3. Khởi chạy `ChatApplication` (mặc định cổng `8080`).

### Chạy toàn bộ qua Docker Compose

Sao chép `.env.example` ở thư mục gốc thành `.env`, cập nhật các giá trị bí mật (`DB_PASSWORD`, `JWT_SECRET`, `MAIL_*`) rồi chạy `docker compose up --build`.
