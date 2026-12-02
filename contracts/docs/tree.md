# Cấu trúc thư mục (`backend/contracts`)

## 1. Tổng quan

Thư mục `contracts/` định nghĩa các hợp đồng dữ liệu JSON Schema dùng chung giữa `core-spring` (Spring Boot) và `realtime-go` (Go Realtime Gateway) khi giao tiếp bất đồng bộ qua Redis:

- **`inbound-client-event.json`**: Schema cho sự kiện từ WebSocket client qua `realtime-go` đẩy vào Redis Stream (`chat:inbound`) để `core-spring` (`RedisInboundConsumer`) xử lý (`MESSAGE`, `TYPING`, `READ_RECEIPT`, `PING`).
- **`outbound-push-event.json`**: Schema cho sự kiện từ `core-spring` (`RedisOutboundPublisher`) phát lên Redis Pub/Sub (`chat:outbound`) để `realtime-go` (`OutboundSubscriber`) phân phối xuống các WebSocket client.

---

## 2. Cây thư mục chi tiết

```text
contracts/
├── docs/
│   └── tree.md
├── inbound-client-event.json
└── outbound-push-event.json
```
