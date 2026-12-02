# Các sự kiện WebSocket thời gian thực (Realtime Events)

REST vẫn là API chính dùng để ghi dữ liệu (kèm luồng ghi bất đồng bộ qua Redis Stream `chat:inbound` khi bật Go Realtime Gateway). Mọi giao dịch cơ sở dữ liệu thành công sẽ chỉ phát sự kiện thời gian thực sau khi đã commit (`AFTER_COMMIT`).

## Kết nối & Định tuyến

- **Endpoint WebSocket:** `/ws`
  - Khi chạy qua Nginx Gateway: `/ws` mặc định định tuyến tới **Go Realtime Gateway** (`realtime-gateway:8081`), có thể trỏ về Spring Boot nếu bật `app.realtime.spring-ws-enabled=true`.
  - **Spring STOMP mode (`spring-ws-enabled=true`):** Hỗ trợ STOMP + SockJS fallback, truyền `Authorization: Bearer <access-token>` trong header `CONNECT`, heartbeat mỗi 15 giây.
  - **Go Gateway mode (`go-broker-enabled=true`):** Raw WebSocket, truyền `Authorization: Bearer <access-token>` hoặc `?token=<access-token>`, Ping/Pong theo `PING_INTERVAL` (mặc định `25s`).
- Refresh token không được chấp nhận để xác thực WebSocket.

## Các kênh đăng ký & Luồng sự kiện

| Kênh đích (Destination) | Các sự kiện (Events) |
| --- | --- |
| `/user/queue/notifications` | Thông báo và trạng thái đã đọc/đã xóa của người dùng đang đăng nhập |
| `/topic/notifications.global` | Thông báo từ quản trị viên gửi tới toàn bộ người dùng |
| `/topic/rooms.{roomId}` | Tin nhắn mới, tin nhắn thu hồi và trạng thái đang nhập tin nhắn trong phòng; người dùng bắt buộc phải là thành viên phòng |
| `/topic/presence` | Trạng thái chuyển đổi trực tuyến / ngoại tuyến (`USER_ONLINE` / `USER_OFFLINE`) |

## Cầu nối Event-Driven giữa Spring Boot & Go Gateway (Redis)

Khi `app.realtime.go-broker-enabled=true`:
1. **Outbound (`chat:outbound` — Redis Pub/Sub):** `WebSocketEventPublisher` phát `WebSocketPushEvent`; sau khi DB commit, `RedisOutboundPublisher` serialize JSON theo `contracts/outbound-push-event.json` lên `chat:outbound` để Go Gateway phân phối tới các socket đang kết nối.
2. **Inbound (`chat:inbound` — Redis Stream):** Go Gateway đẩy gói `MESSAGE` / `READ_RECEIPT` theo `contracts/inbound-client-event.json` vào `chat:inbound`; `RedisInboundConsumer` (group `spring-chat-group`) đọc và gọi trực tiếp các service hiện có trong `modules/user/services/`.
3. **Presence & Room Cache (`chat:presence`, `presence:online`, `room:members:{roomId}`):** `RedisPresenceService` đồng bộ trạng thái online/offline và `lastActiveAt` trong MySQL, đồng thời đồng bộ danh sách thành viên phòng lên Redis cho Go Gateway kiểm tra quyền nhanh.

## Định dạng dữ liệu (Payload format)

Mọi sự kiện đều sử dụng chung cấu trúc vỏ bọc `WebSocketPayload`:

```json
{
  "event": "NEW_MESSAGE",
  "data": {},
  "timestamp": "2026-12-02T12:00:00"
}
```

### Chi tiết các nhóm sự kiện

- **Sự kiện tin nhắn:** `NEW_MESSAGE` và `MESSAGE_DELETED`, với đối tượng `MessageResponse` nằm trong `data`.
- **Sự kiện đang nhập tin nhắn (Typing):** `TYPING_START` và `TYPING_STOP`, với `TypingEventPayload` (`roomId`, `userId`, `name`) nằm trong `data`:
  ```json
  {
    "event": "TYPING_START",
    "data": {
      "roomId": 10,
      "userId": 1,
      "name": "Nguyễn Văn A"
    },
    "timestamp": "2026-12-02T12:00:00"
  }
  ```
- **Sự kiện thông báo:**
  - `NEW_NOTIFICATION`, `NOTIFICATION_UPDATED`, `NOTIFICATION_READ`, `NOTIFICATION_DELETED`: `data` là `NotificationResponse` (hoặc `AdminNotificationResponse` đối với thông báo quản trị).
  - `NOTIFICATIONS_READ_ALL`: `data` là `NotificationUnreadCountResponse` (`{"unreadCount": 0}`).
  - `ROOM_MESSAGE_NOTIFICATIONS_READ`: `data` là `roomId` (`Long`).
- **Sự kiện trạng thái hoạt động (Presence):** `USER_ONLINE` và `USER_OFFLINE`, với `PresenceUpdate` (`userId`, `username`, `online`, `lastActiveAt`) nằm trong `data`.

## Gửi tín hiệu & Ghi dữ liệu

- **Gửi tín hiệu đang nhập tin nhắn:**
  - Spring STOMP: Gửi tới `/app/rooms/{roomId}/typing` với `{"typing": true/false}`.
  - Go Gateway: Gửi JSON frame `{"type": "TYPING", "roomId": 10, "payload": {"typing": true/false}}`.
- **Tạo tin nhắn văn bản:** `POST /api/v1/messages` (`application/json` hoặc `multipart/form-data`) hoặc frame `MESSAGE` qua Go Gateway.
- **Tải lên tệp đính kèm / media:** `POST /api/v1/messages` (`multipart/form-data`, field `fileUrl`).
- **Tạo lời mời kết bạn và thông báo quản trị:** Dùng REST tại `/api/v1/notifications/...` và `/api/v1/admin/notifications`.
- **Mời thành viên vào nhóm:** `PATCH /api/v1/rooms/members/add` và `PATCH /api/v1/rooms/members/respond`.
- **Đánh dấu đã đọc tin nhắn:** `PATCH /api/v1/rooms/read` (hoặc frame `READ_RECEIPT` qua Go Gateway) tự động phát sự kiện `ROOM_MESSAGE_NOTIFICATIONS_READ`.
