# Cấu trúc thư mục (`backend/realtime-go`)

## 1. Tổng quan kiến trúc (`github.com/dienxoaychieu/chat/realtime-gateway`)

- **`cmd/server/`**: Điểm khởi chạy ứng dụng (`main.go`), khởi tạo Redis client, JWT verifier, token blacklist reader, WebSocket hub/upgrader, subscriber và HTTP server.
- **`internal/auth/`**: Xác thực JWT (`JWTVerifier`) dùng chung `JWT_SECRET` với `core-spring`, trích xuất `userId`, `sub`, `role`, `iat` và từ chối token thiếu `sub` hoặc `role`.
- **`internal/broker/`**: Giao tiếp Redis — `RedisClient`, `InboundPublisher` (đẩy `InboundClientEvent` khớp `contracts/realtime/inbound-client-event.json` vào Redis Stream `chat:inbound`) và `OutboundSubscriber` (lắng nghe Redis Pub/Sub `chat:outbound`, phân phối sự kiện và thực thi ngắt socket khi nhận `FORCE_DISCONNECT` trên `/queue/control`).
- **`internal/config/`**: Đọc biến môi trường (`PORT` / `GO_GATEWAY_PORT`, `JWT_SECRET`, `REDIS_ADDR` hoặc `REDIS_HOST`+`REDIS_PORT`, `REDIS_PASSWORD`, `PING_INTERVAL`, `APP_ALLOWED_ORIGINS`, `LOG_LEVEL`, tên channel/stream Redis).
- **`internal/domain/`**: Định nghĩa contract/frame/event (`OutboundPushEvent`, `InboundClientEvent`, `InboundPayload`, `PresenceEvent`, `WebSocketPayload`, `ClientFrame`) và các port (`EventPublisher`, `PresenceStore`, `RoomMembershipReader`, `TokenBlacklistReader`).
- **`internal/repository/`**:
  - `PresenceRedisRepository`: Lưu `presence:online`, `presence:last_seen:*` (định dạng ISO LocalDateTime khớp `core-spring`) và phát `chat:presence`.
  - `RoomCacheRedisRepository`: Đọc cache thành viên phòng (`room:members:*`) do `core-spring` đồng bộ.
  - `TokenBlacklistRedisRepository`: Kiểm tra Access Token bị thu hồi (`auth:blacklist:user:*`, `auth:blacklist:username:*`).
- **`internal/server/`**: Định tuyến HTTP (`/ws`, `/healthz`, `/readyz`) trong `router.go` và tắt server an toàn (`WaitForShutdown`) trong `graceful.go`.
- **`internal/ws/`**: Quản lý kết nối WebSocket — `Upgrader` (kiểm tra JWT + Redis blacklist), `Hub` (sharded map, `DisconnectUser`), `Client` (read/write pump, `CloseGracefully`), và `Handler` (xử lý `SUBSCRIBE`, `UNSUBSCRIBE`, `TYPING`/`TYPING_START`/`TYPING_STOP`, `MESSAGE`, `READ_RECEIPT`, `PING`).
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
│   │   ├── room_cache_redis.go
│   │   └── token_blacklist_redis.go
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
