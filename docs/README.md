# Tài liệu API

Mỗi controller có một tài liệu riêng, tóm tắt mục đích và các endpoint chính:

## 1. API Người dùng (User)
- [Xác thực](auth.md)
- [Người dùng](users.md)
- [Danh bạ](contacts.md)
- [Phòng trò chuyện](rooms.md)
- [Thành viên phòng](room-members.md)
- [Tin nhắn](messages.md)
- [Thông báo](notifications.md)
- [Sự kiện WebSocket](websocket.md)

## 2. API Quản trị (Admin / Dev)
- [Thống kê tổng quan (Dashboard)](admin-dashboard.md)
- [Quản lý người dùng](admin-users.md)
- [Kiểm duyệt nội dung AI & Từ khóa cấm](admin-moderation.md)
- [Thông báo hệ thống](admin-notifications.md)

---

## Quy ước chung

- **Base URL:** Các API REST dùng tiền tố `/api/v1`.
- **Xác thực:** Trừ các endpoint xác thực công khai (`/api/v1/auth/register`, `/login`, `/refresh`, `/password/...`), request cần gửi access token trong header `Authorization: Bearer <access-token>`.
- **Phân quyền Admin:** Các endpoint `/api/v1/admin/**` yêu cầu tài khoản có vai trò `ADMIN` hoặc `DEV` (riêng cập nhật vai trò người dùng yêu cầu `DEV`).
- **Định dạng phản hồi:** Mọi response thành công đều được bọc trong `SuccessResponse` (`status`, `message`, `data`), và lỗi được trả về qua `ErrorResponse` (`status`, `error`, `message`, `errors`).