# Tài liệu API

Mỗi controller có một tài liệu riêng, tóm tắt mục đích và các endpoint chính:

- [Xác thực](auth.md)
- [Người dùng](users.md)
- [Danh bạ](contacts.md)
- [Phòng trò chuyện](rooms.md)
- [Thành viên phòng](room-members.md)
- [Tin nhắn](messages.md)
- [Thông báo](notifications.md)
- [Sự kiện WebSocket](websocket.md)

Các API REST dùng tiền tố `/api/v1`. Trừ các endpoint xác thực công khai, request cần gửi access token trong header `Authorization: Bearer <access-token>`. Response được bọc trong `SuccessResponse`.
