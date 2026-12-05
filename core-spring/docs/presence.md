# PresenceController (`/api/v1/presence`)

Tra cứu trạng thái trực tuyến (`online`) và thời điểm hoạt động gần nhất (`lastActiveAt`) từ Redis. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/users/{userId}` | Lấy trạng thái hoạt động của một người dùng | Path: `userId` |
| `GET` | `/users` | Lấy trạng thái hoạt động hàng loạt theo danh sách ID | Query: `userIds` (`List<Long>`) |
| `GET` | `/rooms/{roomId}` | Lấy trạng thái hoạt động của toàn bộ thành viên trong phòng | Path: `roomId` |
| `GET` | `/friends` | Lấy trạng thái hoạt động của danh sách bạn bè | — |
