# Core Spring (`core-spring`)

Dịch vụ backend trung tâm (REST API & Business Logic Core) của hệ thống Chat, xây dựng trên **Java 27**, **Spring Boot 4.1.1**, **MySQL**, **Redis (Pub/Sub & Streams)** và giao tiếp realtime với `realtime-go`.

---

## 1. Chức năng chính

### Phân hệ Người dùng (`/api/v1/**`)
- **Xác thực & Tài khoản (`/auth`, `/users`):** Đăng ký, xác thực OTP qua email, đăng nhập JWT + Refresh Token (`HttpOnly` cookie), đăng xuất, quên/đặt lại/đổi mật khẩu, tìm kiếm người dùng, cập nhật hồ sơ, avatar & ảnh bìa.
- **Danh bạ & Kết bạn (`/contacts`, `/notifications`):** Quản lý danh bạ, bạn bè, yêu thích, chặn/bỏ chặn, gửi/thu hồi/phản hồi lời mời kết bạn, nhận thông báo realtime và đánh dấu đã đọc.
- **Phòng chat (`/rooms`):** Tạo phòng 1-1 (`PRIVATE`) và nhóm (`GROUP`), đổi tên/ảnh đại diện/ảnh nền, mời/xóa/rời nhóm, phân quyền (`ADMIN`/`MEMBER`), mute thành viên, tắt thông báo phòng, bật chế độ duyệt thành viên, tạo/thu hồi/tham gia qua link mời (`/invites`), ghim/bỏ ghim tin nhắn (`/{roomId}/pins`).
- **Tin nhắn (`/messages`):** Gửi tin nhắn văn bản và tệp đính kèm (ảnh, video, âm thanh, tài liệu tối đa `25MB`), trả lời, nhắc tên (`@mention`), chỉnh sửa, thu hồi, chuyển tiếp nhiều phòng, thả/gỡ cảm xúc, tìm kiếm và xem kho tệp/liên kết.
- **Trạng thái & Báo cáo (`/presence`, `/reports`):** Tra cứu trạng thái online/offline và `lastSeen` qua Redis; gửi báo cáo vi phạm cho tin nhắn, người dùng hoặc phòng chat.
- **Realtime & Kiểm duyệt nền (Redis):** Tiếp nhận sự kiện inbound từ gateway (`MESSAGE`, `TYPING_START`/`TYPING_STOP`, `READ_RECEIPT`, `PING`), phát sự kiện outbound và đẩy/nhận kết quả kiểm duyệt AI & từ khóa cấm.

### Phân hệ Quản trị (`/api/v1/admin/**` — yêu cầu `ADMIN` hoặc `DEV`)
- **Dashboard (`/admin/dashboard`):** Thống kê tổng quan hệ thống, tăng trưởng người dùng/phòng/tin nhắn theo ngày và dung lượng lưu trữ tệp.
- **Quản lý người dùng & phòng (`/admin/users`, `/admin/rooms`):** Lọc/xem chi tiết, khóa/mở khóa tài khoản hoặc phòng chat, phân quyền (`DEV`), ép đăng xuất tức thời, xóa mềm & khôi phục tài khoản.
- **Kiểm duyệt (`/admin/moderation`):** Xem và kết luận cảnh báo vi phạm (`CONFIRMED`/`DISMISSED`), xóa tin nhắn, khóa phòng/tài khoản, tự động khóa khi vượt ngưỡng cảnh cáo, quản lý danh sách từ khóa cấm.
- **Thông báo & Nhật ký (`/admin/notifications`, `/admin/audit-logs`):** Phát/thu hồi thông báo hệ thống (`ALL`/`SPECIFIC`) và tra cứu nhật ký thao tác quản trị.

---

## 2. Cấu hình dự án

Sao chép file mẫu cấu hình trước khi chạy:
```bash
cp src/main/resources/example.application.properties src/main/resources/application.properties
```

Các biến môi trường chính (đã có giá trị mặc định trong [`example.application.properties`](src/main/resources/example.application.properties)):

| Nhóm | Biến môi trường | Mặc định |
| :--- | :--- | :--- |
| **Server & CORS** | `BACKEND_PORT`, `APP_ENV`, `APP_ALLOWED_ORIGINS` | `8080`, `local`, `http://localhost:5173,...` |
| **MySQL** | `DB_HOST`, `DB_PORT`, `DB_NAME` (hoặc `DB`), `DB_USERNAME`, `DB_PASSWORD` | `localhost`, `3306`, `chat_db`, `root`, `123456` |
| **Redis** | `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | `localhost`, `6379`, *(trống)* |
| **Realtime Channels** | `REDIS_CHANNEL_OUTBOUND`, `REDIS_STREAM_INBOUND`, `REDIS_STREAM_GROUP`, `REDIS_CHANNEL_PRESENCE` | `chat:outbound`, `chat:inbound`, `spring-chat-group`, `chat:presence` |
| **Moderation & Storage** | `REDIS_STREAM_MODERATION_TASKS`, `REDIS_STREAM_MODERATION_RESULTS`, `REDIS_STREAM_MODERATION_GROUP`, `MODERATION_WARN_THRESHOLD`, `MODERATION_AUTO_LOCK_DAYS`, `MODERATION_AI_THRESHOLD`, `APP_STORAGE_TYPE` | `moderation:tasks`, `moderation:results`, `spring-moderation-group`, `3`, `7`, `0.7`, `local` |
| **JWT & Mail** | `JWT_SECRET`, `JWT_EXPIRATION`, `JWT_REFRESH_EXPIRATION`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `RESET_PASSWORD_EXPIRATION` | `...`, `15m`, `7d`, `smtp.gmail.com`, `587`, *(trống)*, *(trống)*, `5` |

---

## 3. Cách chạy (Run)

### Cách 1: Chạy cục bộ (Local)
**Yêu cầu:** JDK 27, MySQL 8.x và Redis 7.x đang chạy.
1. Tạo database MySQL (ví dụ `chat_db`) và cấu hình `application.properties` hoặc export biến môi trường tương ứng.
2. Tại thư mục `core-spring/`, chạy:
   - **Linux / macOS:**
     ```bash
     ./mvnw spring-boot:run
     ```
   - **Windows (PowerShell / CMD):**
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```

### Cách 2: Chạy toàn bộ hệ thống bằng Docker Compose
Tại thư mục gốc `backend/` (cấu hình file `.env` từ [`.env.example`](../.env.example)):
```bash
docker compose up -d --build
```
*(Bao gồm `mysql`, `redis`, `core-spring`, `realtime-go` và `nginx` gateway tại cổng `80`).*

---

## 4. Link Swagger / OpenAPI

- **Chạy trực tiếp (`core-spring` cổng `8080`):**
  - Swagger UI: http://localhost:8080/swagger-ui.html
  - OpenAPI JSON: http://localhost:8080/v3/api-docs
- **Chạy qua Nginx Gateway (`docker compose` cổng `80`):**
  - Swagger UI: http://localhost/swagger-ui.html
  - OpenAPI JSON: http://localhost/v3/api-docs
