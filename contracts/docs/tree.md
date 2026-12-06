# Cấu trúc thư mục (`backend/contracts`)

## 1. Tổng quan

Thư mục `contracts/` định nghĩa các hợp đồng JSON Schema dùng chung giữa `core-spring`, `realtime-go` và AI Moderation Worker khi giao tiếp bất đồng bộ qua Redis, được gom theo từng nhóm broker/realtime:

- **`realtime/`**: Hợp đồng sự kiện hai chiều giữa Client <-> Go Gateway <-> Spring Boot (`chat:inbound`, `chat:outbound`):
  - `inbound-client-event.json`: Client -> Go Gateway -> Redis Stream (`chat:inbound`, field `event`) -> `core-spring` (`RedisInboundConsumer` / `InboundEventType`: `MESSAGE`, `TYPING_START`, `TYPING_STOP`, `READ_RECEIPT`, `PING`).
  - `outbound-push-event.json`: `core-spring` (`RedisOutboundPublisher`) -> Redis Pub/Sub (`chat:outbound`) -> Go Gateway -> Client (`/topic/rooms.{roomId}`, `/queue/notifications`, `/queue/control`, `/topic/notifications.global`, `/topic/presence`).
- **`presence/`**: Hợp đồng trạng thái trực tuyến qua Redis Pub/Sub (`chat:presence`):
  - `presence-event.json`: Go Gateway -> `chat:presence` -> `core-spring` (`RedisPresenceListener`).
- **`moderation/`**: Hợp đồng kiểm duyệt nội dung bất đồng bộ với AI Worker qua Redis Stream (`moderation:tasks`, `moderation:results`):
  - `moderation-task-event.json`: `core-spring` (`RedisModerationProducer`) -> `moderation:tasks` -> AI Worker.
  - `moderation-result-event.json`: AI Worker -> `moderation:results` -> `core-spring` (`RedisModerationResultConsumer`).

---

## 2. Cây thư mục chi tiết

```text
contracts/
├── docs/
│   └── tree.md
├── moderation/
│   ├── moderation-result-event.json
│   └── moderation-task-event.json
├── presence/
│   └── presence-event.json
└── realtime/
    ├── inbound-client-event.json
    └── outbound-push-event.json
```

---

## 3. Quy ước mở rộng sự kiện mới

- Thêm sự kiện inbound/outbound WebSocket: cập nhật enum trong `realtime/` (hoặc bổ sung schema payload con vào `realtime/`), đồng bộ với `InboundEventType` và `core/realtime/events/`.
- Thêm sự kiện theo kênh Redis mới (ví dụ `call/`, `analytics/`): tạo thư mục tương ứng trong `contracts/` cùng nhóm broker/realtime tương ứng trong `core-spring`.
