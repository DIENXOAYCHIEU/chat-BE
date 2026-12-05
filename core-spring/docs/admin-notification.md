# AdminNotificationController (`/api/v1/admin/notifications`)

Phát hành, tra cứu lịch sử và thu hồi thông báo hệ thống từ quản trị viên. Yêu cầu vai trò `ADMIN` hoặc `DEV`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `POST` | `/` | Gửi thông báo hệ thống tới tất cả (`ALL`) hoặc danh sách người dùng (`SPECIFIC`) | Body: `title`, `content`, `targetType`, `type`, `recipientIds` |
| `GET` | `/` | Tra cứu lịch sử các đợt thông báo đã phát kèm tỷ lệ đã đọc | Query: `keyword`, `page`, `size` |
| `DELETE` | `/{broadcastId}` | Thu hồi thông báo đã phát và đồng bộ xóa realtime (`NOTIFICATION_DELETED`) | Path: `broadcastId` |
