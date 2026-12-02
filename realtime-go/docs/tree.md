# Cấu trúc thư mục (`backend/realtime-go`)

## 1. Tổng quan kiến trúc (`github.com/dienxoaychieu/chat/realtime-gateway`)

- **`cmd/server/`**: Điểm khởi chạy ứng dụng (`main.go`), khởi tạo Redis client, JWT verifier, WebSocket hub/upgrader, subscriber và HTTP server.
- **`internal/auth/`**: Xác thực JWT (`JWTVerifier`) dùng chung `JWT_SECRET` với `core-spring`, từ chối token thiếu `sub` hoặc `role`.
- **`internal/broker/`**: Giao tiếp Redis — `RedisClient`, `InboundPublisher` (đẩy sự kiện vào Redis Stream `chat:inbound`) và `OutboundSubscriber` (lắng nghe Redis Pub/Sub `chat:outbound` để phát tới client).
- **`internal/config/`**: Đọc biến môi trường (`PORT` / `GO_GATEWAY_PORT`, `JWT_SECRET`, `REDIS_ADDR`, `REDIS_PASSWORD`, `PING_INTERVAL`, `APP_ALLOWED_ORIGINS`, `LOG_LEVEL`, tên các channel/stream Redis).
- **`internal/domain/`**: Định nghĩa cấu trúc frame/event (`OutboundPushEvent`, `InboundClientEvent`, `PresenceEvent`, `ClientFrame`) và các interface (`EventPublisher`, `PresenceStore`, `RoomMembershipReader`).
- **`internal/repository/`**: Lưu và truy vấn Redis cho trạng thái online/offline (`PresenceRedisRepository`) và cache thành viên phòng (`RoomCacheRedisRepository`).
- **`internal/server/`**: Định tuyến HTTP (`/ws`, `/healthz`, `/readyz`) trong `router.go` và tắt server an toàn (`WaitForShutdown`) trong `graceful.go`.
- **`internal/ws/`**: Quản lý kết nối WebSocket — `Upgrader`, `Hub` (sharded map theo username & room subscription), `Client` (read/write pump, ping/pong), và `Handler` (xử lý `SUBSCRIBE`, `UNSUBSCRIBE`, `TYPING`, `MESSAGE`, `READ_RECEIPT`, `PING`).
- **`pkg/logger/`**: Khởi tạo structured JSON logger (`slog`).

---

## 2. Cây thư mục chi tiết

```text
realtime-go/
├── cmd/
│   └── server/
│       └── main.go
├── docs/
│   └── tree.md
├── internal/
│   ├── auth/
│   │   └── jwt_verifier.go
│   ├── broker/
│   │   ├── inbound_publisher.go
│   │   ├── outbound_subscriber.go
│   │   └── redis_client.go
│   ├── config/
│   │   └── config.go
│   ├── domain/
│   │   ├── event.go
│   │   ├── message.go
│   │   └── ports.go
│   ├── repository/
│   │   ├── presence_redis.go
│   │   └── room_cache_redis.go
│   ├── server/
│   │   ├── graceful.go
│   │   └── router.go
│   └── ws/
│       ├── client.go
│       ├── handler.go
│       ├── hub.go
│       └── upgrader.go
├── pkg/
│   └── logger/
│       └── logger.go
├── Dockerfile
├── go.mod
├── go.sum
└── Makefile
```
