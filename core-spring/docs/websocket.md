# Kết nối WebSocket & Cầu nối Realtime (`core-spring` <-> `realtime-go`)

`core-spring` giao tiếp thời gian thực với **Go Realtime Gateway (`realtime-go`)** thông qua **Redis (Pub/Sub & Streams)**. Mọi sự kiện đẩy ra client chỉ được gửi sau khi transaction DB đã commit (`TransactionSynchronization.afterCommit`).

## 1. Kết nối & Xác thực
- **Endpoint WebSocket:** `/ws` (do `realtime-go` phục vụ qua Nginx Gateway).
- **Xác thực:** Dùng chung `JWT_SECRET` với `JwtService`; client gửi Access Token qua header `Authorization: Bearer <token>` hoặc query `?token=<token>` (Refresh Token không hợp lệ cho WS).

## 2. Luồng Redis giữa Spring Boot và Go Gateway
- **Outbound (`chat:outbound` — Redis Pub/Sub):** `RealtimeEventPublisher` -> `RedisOutboundPublisher` phát `RealtimePushEvent` tới Go Gateway.
- **Inbound (`chat:inbound` — Redis Stream, group `spring-chat-group`):** `RedisInboundConsumer` nhận `InboundEnvelope`, xác thực user và phát `InboundBrokerEvent` cho các `@EventListener`:
  - `PING` -> `InboundPingHandler` (gia hạn presence).
  - `MESSAGE` -> `InboundMessageHandler` (tạo tin nhắn và đồng bộ thành viên phòng).
  - `READ_RECEIPT` -> `InboundReadReceiptHandler` (cập nhật `lastReadMessageId`).
  - `TYPING_START` / `TYPING_STOP` -> `InboundTypingHandler` (phát trạng thái gõ phím).
- **Presence (`chat:presence` — Redis Pub/Sub):** `RedisPresenceService` đồng bộ online/offline, ghi `lastActiveAt` vào MySQL và cache thành viên phòng (`room:members:{roomId}`).

## 3. Các kênh đích (`RealtimeDestinations`)
| Destination | Mô tả |
| :--- | :--- |
| `/queue/notifications` | Thông báo cá nhân của người dùng |
| `/queue/control` | Tín hiệu điều khiển phiên (ví dụ `FORCE_DISCONNECT`) |
| `/topic/notifications.global` | Thông báo broadcast toàn hệ thống từ Admin |
| `/topic/rooms.{roomId}` | Tin nhắn, cảm xúc, ghim và typing trong phòng |
| `/topic/presence` | Trạng thái online/offline toàn cục |
