# Các sự kiện WebSocket thời gian thực (Realtime Events)

REST vẫn là API chính dùng để ghi dữ liệu. Một giao dịch (transaction) cơ sở dữ liệu thành công sẽ chỉ phát sự kiện thời gian thực sau khi đã commit; phía client sử dụng các kênh đăng ký (subscription) WebSocket để nhận cập nhật.

## Kết nối (Connection)

- **WebSocket endpoint:** `/ws`
- **SockJS fallback:** `/ws`
- **Header STOMP `CONNECT` (hoặc `STOMP`):** `Authorization: Bearer <access-token>`
- Simple broker gửi tín hiệu nhịp tim (heartbeat) mỗi 15 giây.

Refresh token không được chấp nhận để xác thực WebSocket. Mọi kết nối không có access token hợp lệ sẽ bị từ chối.

## Các kênh đăng ký (Subscriptions)

| Kênh đích (Destination) | Các sự kiện (Events) |
| --- | --- |
| `/user/queue/notifications` | Thông báo và trạng thái đã đọc/đã xóa của người dùng đang đăng nhập |
| `/topic/notifications.global` | Thông báo từ quản trị viên gửi tới toàn bộ người dùng |
| `/topic/rooms.{roomId}` | Tin nhắn mới, tin nhắn thu hồi và trạng thái đang nhập tin nhắn trong phòng; người dùng bắt buộc phải là thành viên của phòng |
| `/topic/presence` | Trạng thái chuyển đổi trực tuyến / ngoại tuyến (online / offline) |

Mọi yêu cầu đăng ký (SUBSCRIBE) vào các kênh đích khác đều bị từ chối. Các gói tin STOMP `SEND` từ client chỉ được phép gửi tới đích `/app/rooms/{roomId}/typing` (do `ChatTypingController` xử lý, yêu cầu là thành viên phòng) để báo trạng thái gõ phím; mọi thao tác ghi dữ liệu khác từ client qua STOMP `SEND` đều bị từ chối và phải thực hiện thông qua REST API.

## Định dạng dữ liệu (Payload format)

Mọi sự kiện đều sử dụng chung một cấu trúc vỏ bọc (envelope):

```json
{
  "event": "NEW_MESSAGE",
  "data": {},
  "timestamp": "2026-11-29T12:00:00"
}
```

### Chi tiết các nhóm sự kiện

- **Sự kiện tin nhắn:** Sử dụng `NEW_MESSAGE` và `MESSAGE_DELETED`, với đối tượng `MessageResponse` nằm trong `data`.
- **Sự kiện đang nhập tin nhắn (Typing):** Sử dụng `TYPING_START` và `TYPING_STOP`, với đối tượng `TypingEventPayload` (`roomId`, `userId`, `name`) nằm trong `data`:
  ```json
  {
    "event": "TYPING_START",
    "data": {
      "roomId": 10,
      "userId": 1,
      "name": "Nguyễn Văn A"
    },
    "timestamp": "2026-11-29T12:00:00"
  }
  ```
- **Sự kiện thông báo:**
  - `NEW_NOTIFICATION`, `NOTIFICATION_UPDATED`, `NOTIFICATION_READ`, `NOTIFICATION_DELETED`: `data` là đối tượng `NotificationResponse`.
  - `NOTIFICATIONS_READ_ALL`: `data` là `NotificationUnreadCountResponse` (`{"unreadCount": 0}`).
  - `ROOM_MESSAGE_NOTIFICATIONS_READ`: `data` là `roomId` (kiểu số `Long`).
- **Sự kiện trạng thái hoạt động (Presence):** Sử dụng `USER_ONLINE` và `USER_OFFLINE`, với đối tượng `PresenceUpdate` (`userId`, `username`, `online`, `lastActiveAt`) nằm trong `data`.

## Gửi tín hiệu & Ghi dữ liệu

- **Gửi tín hiệu đang nhập tin nhắn:** Client gửi STOMP `SEND` tới `/app/rooms/{roomId}/typing` với payload `{"typing": true}` khi bắt đầu nhập và `{"typing": false}` khi dừng nhập.
- **Tạo tin nhắn văn bản:** Gọi `POST /api/v1/messages` với dữ liệu JSON hoặc `multipart/form-data`.
- **Tải lên tệp đính kèm / media:** Gọi `POST /api/v1/messages` dưới dạng `multipart/form-data`; tải tệp lên thông qua trường `fileUrl`.
- **Tạo lời mời kết bạn và thông báo quản trị:** Sử dụng các REST endpoint hiện có tại `/api/v1/notifications/...` và `/api/v1/admin/notifications`.
- **Mời thành viên vào nhóm:** Sử dụng `PATCH /api/v1/rooms/members/add` và `PATCH /api/v1/rooms/members/respond`.
- **Đánh dấu đã đọc tin nhắn:** Gọi `PATCH /api/v1/rooms/read` sẽ tự động đánh dấu đã đọc cho thông báo tin nhắn tổng hợp của phòng đó và phát ra sự kiện `ROOM_MESSAGE_NOTIFICATIONS_READ`.

## Lưu ý triển khai

In-memory simple broker phù hợp cho hệ thống chạy đơn lẻ (single instance). Nếu triển khai đa máy chủ (multi-instance), hệ thống cần sử dụng shared broker relay (như RabbitMQ hoặc ActiveMQ) để tất cả các instance có thể phân phối sự kiện đồng bộ tới các client đang kết nối.