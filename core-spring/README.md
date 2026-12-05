# Core Spring (`core-spring`)

`core-spring` là dịch vụ backend trung tâm (REST API & Business Logic Core) của hệ thống Chat, xây dựng trên **Java 27** và **Spring Boot 4.1.1**. Dịch vụ đảm nhiệm nghiệp vụ người dùng, xác thực JWT/OTP, quản trị hệ thống, lưu trữ MySQL, lưu tệp cục bộ, gửi email bất đồng bộ và trao đổi sự kiện realtime với **Go Realtime Gateway (`realtime-go`)** qua **Redis (Pub/Sub & Streams)**.

---

## 1. Công nghệ & Kiến trúc tổng quan

- **Framework & Ngôn ngữ:** Java 27, Spring Boot `4.1.1`, Spring Web MVC, Bean Validation, Lombok, ModelMapper
- **Dữ liệu & Lưu trữ:** Spring Data JPA / Hibernate, MySQL, JPA Auditing, lưu tệp cục bộ (`/uploads/**`)
- **Bảo mật:** Spring Security (Stateless), JWT (`jjwt` `0.12.6`), BCrypt, `HttpOnly` Refresh Cookie
- **Realtime & Kiểm duyệt:** Spring Data Redis (`chat:outbound`, `chat:inbound`, `chat:presence`, `moderation:tasks`, `moderation:results`)
- **OpenAPI / Swagger UI:** `/swagger-ui.html` (JSON tại `/v3/api-docs`)

### Phân lớp mã nguồn (`src/main/java/com/dienxoaychieu/chat/`)

| Package | Vai trò |
| :--- | :--- |
| `config/` | Cấu hình ứng dụng (`AppProperties`, `JpaAuditingConfig`, `ModelMapperConfig`, `OpenApiConfig`, `RedisConfig`, `WebConfig`). |
| `security/` | Bảo mật & JWT (`SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`, `UserDetailsServiceImpl`). |
| `core/` | Phần lõi dùng chung (`broker/`, `constants/`, `converters/`, `dtos/`, `entities/`, `enums/`, `exceptions/`, `interfaces/`, `realtime/`, `repositories/`, `services/` nhóm theo module, `validators/`). |
| `modules/user/` | Phân hệ người dùng cuối tổ chức theo tầng: `controllers/v1/`, `dtos/`, `handlers/`, `helpers/`, `mappers/`, `services/`, `validators/`. |
| `modules/admin/` | Phân hệ quản trị (`ADMIN` / `DEV`) tổ chức theo tầng: `controllers/v1/`, `dtos/`, `helpers/`, `mappers/`, `services/`, `validators/`. |

---

## 2. Tổng hợp tài liệu (`docs/*.md`)

Mục lục tài liệu chính xem tại [docs/README.md](docs/README.md).

### A. API Người dùng (`modules/user`)

| Tài liệu | Controller / Base Path | Nội dung tóm tắt |
| :--- | :--- | :--- |
| [auth.md](docs/auth.md) | `AuthController` (`/api/v1/auth`) | Đăng ký, xác thực OTP email, đăng nhập, refresh cookie, đăng xuất, quên/đặt lại/thiết lập mật khẩu. |
| [users.md](docs/users.md) | `UserController` (`/api/v1/users`) | Tìm kiếm người dùng, cập nhật hồ sơ, đổi mật khẩu, tải lên avatar & ảnh bìa. |
| [contacts.md](docs/contacts.md) | `ContactController` (`/api/v1/contacts`) | Thêm liên hệ, danh sách bạn bè/yêu thích/bị chặn, tìm kiếm, chặn/bỏ chặn, xóa mềm & khôi phục. |
| [rooms.md](docs/rooms.md) | `RoomController` (`/api/v1/rooms`) | Tạo & truy vấn phòng 1-1/nhóm, đổi tên/ảnh/cài đặt duyệt, mute, tắt thông báo, đánh dấu đã đọc, kho đính kèm, giải tán nhóm. |
| [room-members.md](docs/room-members.md) | `RoomMemberController` (`/api/v1/rooms`) | Xem thành viên & hàng đợi duyệt, mời/xóa thành viên, phản hồi lời mời, duyệt/hủy yêu cầu tham gia, phân quyền. |
| [room-invites.md](docs/room-invites.md) | `RoomInviteController` (`/api/v1/rooms`) | Tạo, liệt kê, thu hồi link mời nhóm, xem trước và tham gia nhóm qua mã mời. |
| [room-pins.md](docs/room-pins.md) | `RoomPinController` (`/api/v1/rooms/{roomId}/pins`) | Xem danh sách, ghim và bỏ ghim tin nhắn trong phòng chat. |
| [messages.md](docs/messages.md) | `MessageController` (`/api/v1/messages`) | Gửi tin nhắn văn bản/tệp, lịch sử, tìm kiếm, chỉnh sửa, thả cảm xúc, chuyển tiếp và thu hồi tin nhắn. |
| [notifications.md](docs/notifications.md) | `NotificationController` (`/api/v1/notifications`) | Gửi/thu hồi/phản hồi lời mời kết bạn, xem thông báo, đếm chưa đọc, đánh dấu đã đọc và xóa thông báo. |
| [presence.md](docs/presence.md) | `PresenceController` (`/api/v1/presence`) | Tra cứu trạng thái trực tuyến (`online`, `lastActiveAt`) theo user, danh sách user, phòng chat và bạn bè. |
| [reports.md](docs/reports.md) | `ReportController` (`/api/v1/reports`) | Gửi báo cáo vi phạm đối với tin nhắn, tài khoản hoặc phòng chat. |

### B. API Quản trị (`modules/admin`)

| Tài liệu | Controller / Base Path | Nội dung tóm tắt |
| :--- | :--- | :--- |
| [admin-dashboard.md](docs/admin-dashboard.md) | `AdminDashboardController` (`/api/v1/admin/dashboard`) | Thống kê tổng quan hệ thống, tăng trưởng theo ngày và dung lượng lưu trữ tệp. |
| [admin-user.md](docs/admin-user.md) | `AdminUserController` (`/api/v1/admin/users`) | Lọc & xem chi tiết user, khóa/mở khóa, phân quyền (`DEV`), ép đăng xuất, xóa mềm & khôi phục. |
| [admin-room.md](docs/admin-room.md) | `AdminRoomController` (`/api/v1/admin/rooms`) | Lọc & tìm kiếm phòng chat toàn hệ thống, xem chi tiết thành viên và khóa/mở khóa phòng. |
| [admin-moderation.md](docs/admin-moderation.md) | `AdminModerationController` (`/api/v1/admin/moderation`) | Lọc/chi tiết/kết luận cảnh báo vi phạm, gỡ tin nhắn, khóa phòng và quản lý từ khóa cấm. |
| [admin-notification.md](docs/admin-notification.md) | `AdminNotificationController` (`/api/v1/admin/notifications`) | Phát thông báo hệ thống (`ALL`/`SPECIFIC`), xem lịch sử gửi và thu hồi thông báo. |
| [admin-audit.md](docs/admin-audit.md) | `AdminAuditLogController` (`/api/v1/admin/audit-logs`) | Tra cứu nhật ký thao tác kiểm toán của quản trị viên theo bộ lọc. |

### C. Realtime & Kiến trúc

| Tài liệu | Nội dung tóm tắt |
| :--- | :--- |
| [websocket.md](docs/websocket.md) | Kết nối WebSocket `/ws` qua Go Gateway, xác thực JWT, luồng Redis `chat:outbound` / `chat:inbound` / `chat:presence` và các kênh đích. |
| [realtime-events.md](docs/realtime-events.md) | Cấu trúc `RealtimePayload` và danh sách toàn bộ sự kiện trong `RealtimeEvents`. |
| [chat-typing.md](docs/chat-typing.md) | Luồng gửi và broadcast trạng thái đang nhập (`TYPING_START` / `TYPING_STOP`). |
| [tree.md](docs/tree.md) | Cây thư mục chi tiết mã nguồn `src/` của `core-spring`. |

---

## 3. Biến môi trường & Khởi chạy nhanh

### Biến môi trường chính ([example.application.properties](src/main/resources/example.application.properties))
- **Server & Env:** `BACKEND_PORT` (`8080`), `APP_ENV` (`local`/`ngrok`/`prod`), `APP_ALLOWED_ORIGINS`
- **MySQL:** `DB_HOST`, `DB_PORT`, `DB_NAME` (`chat_db`), `DB_USERNAME`, `DB_PASSWORD`
- **Redis & Realtime:** `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, `REDIS_CHANNEL_OUTBOUND` (`chat:outbound`), `REDIS_STREAM_INBOUND` (`chat:inbound`), `REDIS_STREAM_GROUP` (`spring-chat-group`), `REDIS_CHANNEL_PRESENCE` (`chat:presence`)
- **Moderation & Storage:** `REDIS_STREAM_MODERATION_TASKS` (`moderation:tasks`), `REDIS_STREAM_MODERATION_RESULTS` (`moderation:results`), `REDIS_STREAM_MODERATION_GROUP`, `MODERATION_WARN_THRESHOLD` (`3`), `MODERATION_AUTO_LOCK_DAYS` (`7`), `MODERATION_AI_THRESHOLD` (`0.7`), `APP_STORAGE_TYPE` (`local`)
- **JWT & Mail:** `JWT_SECRET`, `JWT_EXPIRATION` (`15m`), `JWT_REFRESH_EXPIRATION` (`7d`), `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `RESET_PASSWORD_EXPIRATION` (`5`)

### Khởi chạy cục bộ
1. Tạo database MySQL (ví dụ `chat_db`), sao chép `src/main/resources/example.application.properties` thành `application.properties`.
2. Chạy ứng dụng:
   ```bash
   ./mvnw spring-boot:run
   ```
   Hoặc trên Windows:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. Mở Swagger UI tại `http://localhost:8080/swagger-ui.html`. (Nếu build container, xem [`Dockerfile`](Dockerfile)).
