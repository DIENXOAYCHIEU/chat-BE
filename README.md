# Chat Backend — Hướng dẫn chạy dự án

Thư mục `backend/` chứa toàn bộ dịch vụ phía máy chủ của hệ thống chat thời gian thực: Core Backend (Spring Boot + MySQL + Redis), Realtime WebSocket Gateway (Go), Reverse Proxy (Nginx) và JSON Schema contracts dùng chung.

---

## 1. Kiến trúc thư mục

```text
backend/
├── core-spring/          # Spring Boot 4.1.1 (Java 27) — REST API, nghiệp vụ, Redis Streams/PubSub
├── realtime-go/          # Go 1.23 — WebSocket Gateway (/ws), presence, JWT & blacklist check
├── gateway/              # Nginx Reverse Proxy (cấu hình nginx.conf & Dockerfile)
├── contracts/            # JSON Schema dùng chung (realtime/, presence/, moderation/)
├── docker-compose.yml    # Docker Compose phục vụ toàn bộ backend (mysql, redis, backend, realtime-gateway, nginx)
└── .env.example          # Mẫu biến môi trường MySQL cho Docker Compose
```

---

## 2. Chạy Backend qua Docker Compose

1. Tạo file `backend/.env` từ [`.env.example`](.env.example):

   ```env
   DB=chat_db
   DB_USERNAME=root
   DB_PASSWORD=your_strong_mysql_password
   DB_PORT=3306
   ```

   *(Các cấu hình riêng của từng dịch vụ tự nạp từ [application.properties](core-spring/src/main/resources/application.properties) và [config.go](realtime-go/internal/config/config.go); `docker-compose.yml` chỉ override `DB_HOST=mysql` và `REDIS_HOST=redis`.)*

2. Khởi chạy toàn bộ dịch vụ backend từ thư mục `backend/`:

   ```bash
   cd backend
   docker compose up -d --build
   ```

3. Kiểm tra & truy cập qua Nginx Gateway (cổng `80`):
   - REST API: `http://localhost/api/...`
   - Swagger UI: `http://localhost/swagger-ui.html`
   - WebSocket: `ws://localhost/ws`
   - Healthcheck: `http://localhost/healthz`, `http://localhost/readyz`

4. Dừng hệ thống:

   ```bash
   cd backend
   docker compose down
   ```

---

## 3. Chạy Local Development (từng service)

### Yêu cầu môi trường

- **Java**: JDK 27, **Maven**: Maven 3.9+ (hoặc `mvnw` / `mvnw.cmd`)
- **Go**: Go 1.23+
- **Cơ sở dữ liệu & Cache**: MySQL 8.0 và Redis 7+

### Bước 1: Bật MySQL và Redis

Có thể dùng MySQL/Redis cài trực tiếp trên máy hoặc chạy 2 container hạ tầng:

```bash
cd backend
docker compose up -d mysql redis
```

### Bước 2: Chạy `core-spring` (cổng `8080`)

Trên **Windows (PowerShell)**:

```powershell
cd backend/core-spring
.\mvnw.cmd spring-boot:run
```

Trên **Linux / macOS**:

```bash
cd backend/core-spring
./mvnw spring-boot:run
```

### Bước 3: Chạy `realtime-go` (cổng `8081`)

```bash
cd backend/realtime-go
go run ./cmd/server
```

---

## 4. Lệnh build / kiểm tra nhanh

- **Core Spring**:
  ```bash
  cd backend/core-spring
  mvn test-compile # Hoặc .\mvnw.cmd test-compile
  ```
- **Realtime Go**:
  ```bash
  cd backend/realtime-go
  go build -o bin/realtime-gateway ./cmd/server
  go test -v -race ./...
  ```
