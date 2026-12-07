# Cấu trúc thư mục (`backend/realtime-go`)

## 1. Tổng quan kiến trúc (`github.com/dienxoaychieu/chat/realtime-gateway`)

- **`cmd/server/`**: Điểm khởi chạy ứng dụng (`main.go`), khởi tạo Redis client, Prometheus metrics, JWT verifier, token blacklist reader, service layer (`ChatService`, `PresenceService`), rate limiter, WebSocket hub/upgrader, subscriber và HTTP server.
- **`cmd/contract-gen/`**: Công cụ CLI tự động sinh đặc tả AsyncAPI 2.4.0 (`asyncapi.json`) bằng `swaggest/go-asyncapi` từ các domain struct trong `internal/domain`.
- **`docs/`**: Chứa `tree.md`, file `asyncapi.json` tự động sinh và `embed.go` (`//go:embed asyncapi.json`).
- **`internal/auth/`**: Xác thực JWT (`JWTVerifier`) dùng chung `JWT_SECRET` với `core-spring`, trích xuất `userId`, `sub`, `role`, `iat` và từ chối token thiếu `sub` hoặc `role`.
- **`internal/broker/`**: Giao tiếp Redis — `RedisClient`, `InboundPublisher` (đẩy `InboundClientEvent` vào Redis Stream `chat:inbound`) và `OutboundSubscriber` (lắng nghe Redis Pub/Sub `chat:outbound`, đo metrics outbound và phân phối sự kiện / `FORCE_DISCONNECT`).
- **`internal/config/`**: Đọc biến môi trường (`APP_ENV`, `PORT` / `GO_GATEWAY_PORT`, `JWT_SECRET`, `REDIS_ADDR` / `REDIS_HOST`+`REDIS_PORT`, `PING_INTERVAL`, `WS_MAX_TABS_PER_USER`, `WS_MESSAGE_*`, `WS_TYPING_*`, `WS_DOCS_SPEC_PATH`, v.v.).
- **`internal/domain/`**: Tập trung toàn bộ định nghĩa sự kiện WebSocket (tên event, version `EventContractVersion`, `event.go`, `message.go`) và các port (`ports.go`).
- **`internal/repository/`**:
  - `PresenceRedisRepository`: Lưu `presence:online`, `presence:last_seen:*` và phát `chat:presence`.
  - `RoomCacheRedisRepository`: Đọc cache thành viên phòng (`room:members:*`) do `core-spring` đồng bộ.
  - `TokenBlacklistRedisRepository`: Kiểm tra Access Token bị thu hồi (`auth:blacklist:user:*`, `auth:blacklist:username:*`).
- **`internal/service/`**:
  - `ChatService` (`chat_service.go`): Tách logic điều phối nghiệp vụ inbound (`SubscribeRoom`, `UnsubscribeRoom`, `HandleMessage`, `HandleTyping`, `HandleReadReceipt`, `HandlePing`) và kiểm tra quyền phòng khỏi tầng WebSocket transport.
  - `PresenceService` (`presence_service.go`): Điều phối trạng thái online/offline và heartbeat lên Redis.
- **`internal/server/`**: Định tuyến HTTP (`/ws`, `/healthz`, `/readyz`, `/metrics`, và `/docs/ws` + `/docs/ws/asyncapi.json` ở môi trường dev/staging) trong `router.go` và tắt server an toàn (`WaitForShutdown`) trong `graceful.go`.
- **`internal/ws/`**: Quản lý kết nối WebSocket — `Upgrader` (kiểm tra JWT, blacklist & giới hạn tab), `Hub` (sharded map, `RegisterWithLimit`, `DisconnectUser`), `Client` (read/write pump, `CloseGracefully`), `Handler` (transport adapter), `RateLimiter` (chống spam tin nhắn/typing và giới hạn số tab mỗi user) và `hub_test.go` (concurrency tests).
- **`pkg/logger/`**: Khởi tạo structured JSON logger (`slog`).
- **`pkg/metrics/`**: Prometheus metrics (`active_connections`, `inbound_messages_total`, `outbound_messages_total`, `dropped_messages_total`).

---

## 2. Cây thư mục chi tiết

```text
realtime-go/
├── cmd/
│   ├── server/
│   │   └── main.go
│   └── contract-gen/
│       └── main.go
├── docs/
│   ├── asyncapi.json
│   ├── embed.go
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
│   ├── service/
│   │   ├── chat_service.go
│   │   └── presence_service.go
│   ├── server/
│   │   ├── graceful.go
│   │   ├── router.go
│   │   └── router_test.go
│   └── ws/
│       ├── client.go
│       ├── handler.go
│       ├── hub.go
│       ├── hub_test.go
│       ├── ratelimiter.go
│       └── upgrader.go
├── pkg/
│   ├── logger/
│   │   └── logger.go
│   └── metrics/
│       └── prometheus.go
├── Dockerfile
├── go.mod
├── go.sum
├── Makefile
└── tygo.yaml
```
