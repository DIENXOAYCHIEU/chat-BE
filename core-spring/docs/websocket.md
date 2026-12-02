# Các sự kiện WebSocket thời gian thực (Realtime Events)

REST vẫn là API chính dùng để ghi dữ liệu (và hệ thống cũng hỗ trợ nhận frame `MESSAGE` / `READ_RECEIPT` qua Redis Stream khi bật Go Realtime Gateway). Mọi giao dịch cơ sở dữ liệu thành công trong Spring Boot đều chỉ phát sự kiện thời gian thực sau khi transaction đã commit (`TransactionPhase.AFTER_COMMIT`).

## Chế độ vận hành (Feature Flags)

Hệ thống hỗ trợ chuyển đổi linh hoạt giữa 2 chế độ trong `application.properties`:

1. **Spring STOMP WebSocket (`app.realtime.spring-ws-enabled=true`, mặc định khi chạy lẻ `backend/`):**
   - `WebSocketConfig`, `WebSocketAuthInterceptor`, `WebSocketEventListener`, `WebSocketPresenceListener` và `ChatTypingController` hoạt động trực tiếp trên Spring Boot.
2. **Go Realtime Gateway + Redis (`app.realtime.go-broker-enabled=true`, mặc định trong `docker-compose.yml`):**
   - Nginx Gateway định tuyến `/ws` tới `realtime-gateway` (Go, `:8081`).
   - Spring Boot và Go Gateway giao tiếp qua Redis:
     - **Outbound (`chat:outbound` - Redis Pub/Sub):** `RedisOutboundPublisher` bắn `WebSocketPushEvent` (`contracts/outbound-push-event.json`) -> Go Gateway đẩy tới socket client.
     - **Inbound (`chat:inbound` - Redis Stream):** Go Gateway đẩy `InboundClientEvent` (`contracts/inbound-client-event.json`) -> `RedisInboundConsumer` (nhóm `spring-chat-group`) gọi lại các service trong `modules/user/services/`.
     - **Presence & Room Cache (`chat:presence`, `presence:online`, `room:members:{roomId}`):** `RedisPresenceService` đồng bộ trạng thái Online/Offline về MySQL (`lastActiveAt`) và cache danh sách thành viên phòng trên Redis.

## Kết nối (Connection)

- **Endpoint:** `/ws` (qua Nginx hoặc trực tiếp tới backend/gateway)
- **Xác thực:** Dùng chung `JWT_SECRET` giữa Spring Boot (`JwtService`) và Go Gateway (`jwt_verifier.go`).
  - **Spring STOMP:** Header STOMP `CONNECT` (hoặc `STOMP`): `Authorization: Bearer <access-token>` (hỗ trợ SockJS fallback).
  - **Go Gateway (Raw WebSocket):** Header `Authorization: Bearer <access-token>` hoặc query `?token=<access-token>`.
- Refresh token (không có claim `role`) bị từ chối khi kết nối WebSocket.

## Các kênh đăng ký (Subscriptions - Spring STOMP)

| Kênh đích (Destination) | Các sự kiện (Events) |
| --- | --- |
| `/user/queue/notifications` | Thông báo và trạng thái đã đọc/đã xóa của người dùng đang đăng nhập |
| `/topic/notifications.global` | Thông báo từ quản trị viên gửi tới toàn bộ người dùng |
| `/topic/rooms.{roomId}` | Tin nhắn mới, tin nhắn thu hồi và trạng thái đang nhập tin nhắn trong phòng; yêu cầu là thành viên phòng |
| `/topic/presence` | Trạng thái chuyển đổi trực tuyến / ngoại tuyến (online / offline) |

## Giao thức JSON Frame (Go Realtime Gateway)

Client kết nối tới Go Gateway gửi JSON frame theo cấu trúc:
- `SUBSCRIBE` / `UNSUBSCRIBE`: `{"type": "SUBSCRIBE", "roomId": 10}`
- `TYPING`: `{"type": "TYPING", "roomId": 10, "payload": {"typing": true}}` (Go Gateway phát trực tiếp tại chỗ cho phòng)
- `MESSAGE`: `{"type": "MESSAGE", "roomId": 10, "payload": {"type": "TEXT", "content": "Xin chào", "replyToId": null}}` (đẩy vào `chat:inbound` để Spring lưu DB và broadcast lại qua `chat:outbound`)
- `READ_RECEIPT`: `{"type": "READ_RECEIPT", "roomId": 10, "payload": {"lastReadMessageId": 150}}`
- `PING`: `{"type": "PING"}` (Go cập nhật presence và trả về `PONG`)

## Định dạng dữ liệu đẩy xuống Client (Payload format)

Mọi sự kiện đẩy ra đều sử dụng chung cấu trúc `WebSocketPayload`:

```json
{
  "event": "NEW_MESSAGE",
  "data": {},
  "timestamp": "2026-12-02T12:00:00"
}
```

### Chi tiết các nhóm sự kiện

- **Sự kiện tin nhắn:** `NEW_MESSAGE`, `MESSAGE_DELETED` (`data` là `MessageResponse`).
- **Sự kiện đang nhập tin nhắn (Typing):** `TYPING_START`, `TYPING_STOP` (`data` là `TypingEventPayload`: `roomId`, `userId`, `name`).
- **Sự kiện thông báo:**
  - `NEW_NOTIFICATION`, `NOTIFICATION_UPDATED`, `NOTIFICATION_READ`, `NOTIFICATION_DELETED`: `data` là `NotificationResponse` / `AdminNotificationResponse`.
  - `NOTIFICATIONS_READ_ALL`: `data` là `NotificationUnreadCountResponse` (`{"unreadCount": 0}`).
  - `ROOM_MESSAGE_NOTIFICATIONS_READ`: `data` là `roomId` (`Long`).
- **Sự kiện trạng thái hoạt động (Presence):** `USER_ONLINE`, `USER_OFFLINE` (`data` là `PresenceUpdate`: `userId`, `username`, `online`, `lastActiveAt`).
