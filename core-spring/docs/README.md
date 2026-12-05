# Tài liệu Backend & API (`docs/`)

Tổng hợp tài liệu ngắn gọn cho toàn bộ 17 API controller (`/api/v1/**`), luồng realtime Redis/WebSocket và kiến trúc mã nguồn của `core-spring`.

## 1. API Người dùng (`modules/user`)
- [Xác thực (`AuthController`)](auth.md)
- [Hồ sơ & tìm kiếm người dùng (`UserController`)](users.md)
- [Danh bạ & bạn bè (`ContactController`)](contacts.md)
- [Phòng trò chuyện (`RoomController`)](rooms.md)
- [Thành viên phòng (`RoomMemberController`)](room-members.md)
- [Link mời nhóm (`RoomInviteController`)](room-invites.md)
- [Ghim tin nhắn (`RoomPinController`)](room-pins.md)
- [Tin nhắn (`MessageController`)](messages.md)
- [Thông báo & kết bạn (`NotificationController`)](notifications.md)
- [Trạng thái trực tuyến (`PresenceController`)](presence.md)
- [Báo cáo vi phạm (`ReportController`)](reports.md)

## 2. API Quản trị (`modules/admin`)
> Yêu cầu vai trò `ADMIN` hoặc `DEV` (riêng đổi role người dùng yêu cầu `DEV`).

- [Thống kê Dashboard (`AdminDashboardController`)](admin-dashboard.md)
- [Quản lý người dùng (`AdminUserController`)](admin-user.md)
- [Quản lý phòng chat (`AdminRoomController`)](admin-room.md)
- [Kiểm duyệt & từ khóa cấm (`AdminModerationController`)](admin-moderation.md)
- [Thông báo hệ thống (`AdminNotificationController`)](admin-notification.md)
- [Nhật ký kiểm toán (`AdminAuditLogController`)](admin-audit.md)

## 3. Realtime & Kiến trúc
- [Kết nối WebSocket & cầu nối Redis](websocket.md)
- [Danh sách sự kiện Realtime (`RealtimeEvents`)](realtime-events.md)
- [Trạng thái đang nhập (`Typing`)](chat-typing.md)
- [Cấu trúc thư mục mã nguồn](tree.md)

## Quy ước API chung
- **Base path:** `/api/v1/**`
- **Phản hồi chuẩn:** `SuccessResponse<T>` (`status`, `message`, `data`, `timestamp`) và `ErrorResponse` (`status`, `error`, `message`, `details`, `timestamp`).
- **Swagger UI:** `/swagger-ui.html` (OpenAPI JSON tại `/v3/api-docs`).
