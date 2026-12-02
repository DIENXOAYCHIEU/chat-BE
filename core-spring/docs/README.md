# Tài liệu Backend & API

Mỗi controller và thành phần realtime có một tài liệu riêng, tóm tắt mục đích, endpoint và cấu trúc dữ liệu:

## 1. API Người dùng (User — `modules/user`)
- [Xác thực](auth.md)
- [Người dùng](users.md)
- [Danh bạ](contacts.md)
- [Phòng trò chuyện](rooms.md)
- [Thành viên phòng](room-members.md)
- [Tin nhắn](messages.md)
- [Thông báo](notifications.md)
- [Trạng thái đang nhập (Typing)](chat-typing.md)
- [Sự kiện WebSocket (Tổng quan)](websocket.md)
- [Sự kiện thời gian thực (Chi tiết)](realtime-events.md)

## 2. API Quản trị (Admin / Dev — `modules/admin`)
- [Thống kê tổng quan (Dashboard)](admin-dashboard.md)
- [Quản lý người dùng](admin-user.md)
- [Kiểm duyệt nội dung AI & Từ khóa cấm](admin-moderation.md)
- [Thông báo hệ thống](admin-notification.md)

## 3. Kiến trúc hệ thống & Cấu trúc mã nguồn
- [Cấu trúc thư mục Backend](tree.md)
- **Phân lớp trong `core-spring/` (`com.dienxoaychieu.chat`):**
  - `config/`: Cấu hình ứng dụng (`AppProperties`, `ModelMapperConfig`, `OpenApiConfig`, `RedisConfig`, `WebConfig`, `WebSocketConfig`).
  - `security/`: `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`, `UserDetailsServiceImpl`, `WebSocketAuthInterceptor`.
  - `common/`: `constants/`, `converters/`, `dtos/` (`SuccessResponse`, `ErrorResponse`), `enums/`, `interfaces/`, `utils/`, `validators/`.
  - `core/`: Phần lõi dùng chung (`entities/`, `converters/`, `repositories/`, `exceptions/`, `interfaces/`, `services/`, `websocket/`, `broker/`).
  - `modules/user/` & `modules/admin/`: Tách biệt hoàn toàn theo vai trò, không phụ thuộc chéo giữa hai module.
- **Kiến trúc Hybrid Realtime (Nginx + Spring Boot + Redis + Go Gateway):**
  - **Nginx Gateway (`/`)**: Định tuyến `/api/**`, `/uploads/**`, `/swagger-ui/**`, `/v3/api-docs/**` tới Spring Boot (`:8080`), và `/ws` tới Go Realtime Gateway (`:8081`, hoặc chuyển về Spring Boot nếu bật `spring-ws-enabled`).
  - **Feature Flags (`application.properties`):**
    - `app.realtime.spring-ws-enabled` (mặc định `true` khi chạy lẻ backend): Bật/tắt STOMP WebSocket nội bộ của Spring Boot.
    - `app.realtime.go-broker-enabled` (mặc định `false` khi chạy lẻ, `true` trong Docker Compose): Bật/tắt cầu nối Redis (`RedisOutboundPublisher`, `RedisInboundConsumer`, `RedisPresenceService`) giao tiếp với Go Realtime Gateway.

---

## Quy ước chung

- **Base URL:** Các API REST dùng tiền tố `/api/v1`.
- **Xác thực:** Trừ các endpoint xác thực công khai (`/api/v1/auth/register`, `/login`, `/refresh`, `/password/...`), request cần gửi access token trong header `Authorization: Bearer <access-token>`.
- **Phân quyền Admin:** Các endpoint `/api/v1/admin/**` yêu cầu tài khoản có vai trò `ADMIN` hoặc `DEV` (riêng cập nhật vai trò người dùng yêu cầu `DEV`).
- **Định dạng phản hồi:** Mọi response thành công đều được bọc trong `SuccessResponse` (`status`, `message`, `data`, `timestamp`), và lỗi được trả về qua `ErrorResponse` (`status`, `error`, `message`, `details`, `timestamp`).
