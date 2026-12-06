# Cấu trúc thư mục (`backend/gateway`)

## 1. Tổng quan

Thư mục `gateway/` chứa cấu hình Nginx Reverse Proxy đóng vai trò cổng vào duy nhất cho hệ thống backend khi chạy qua Docker Compose:

- **`Dockerfile`**: Đóng gói image `nginx:1.27-alpine` và nạp `nginx.conf` làm cấu hình mặc định (`/etc/nginx/conf.d/default.conf`).
- **`nginx.conf`**: Định tuyến lưu lượng HTTP/WebSocket cho backend (giới hạn `client_max_body_size 26M` đồng bộ với giới hạn upload `25MB` của `core-spring`):
  - `/api/`, `/uploads/`, `/swagger-ui`, `/v3/api-docs` -> `core-spring` (`backend:8080`).
  - `/ws`, `/healthz`, `/readyz` -> `realtime-go` (`realtime-gateway:8081`) với cấu hình nâng cấp WebSocket (`Upgrade`, `Connection`, `proxy_buffering off`).
  - `/` -> JSON kiểm tra trạng thái gateway (`200 OK`).

---

## 2. Cây thư mục chi tiết

```text
gateway/
├── docs/
│   └── tree.md
├── Dockerfile
└── nginx.conf
```
