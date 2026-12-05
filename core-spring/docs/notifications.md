# NotificationController (`/api/v1/notifications`)

Quản lý thông báo cá nhân và luồng gửi/thu hồi/phản hồi lời mời kết bạn. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `POST` | `/friend-requests/{targetUserId}` | Gửi lời mời kết bạn tới người dùng | Path: `targetUserId` |
| `DELETE` | `/friend-requests/{targetUserId}` | Thu hồi lời mời kết bạn đã gửi | Path: `targetUserId` |
| `PATCH` | `/friend-requests/respond` | Chấp nhận hoặc từ chối lời mời kết bạn (`ACCEPTED`/`REJECTED`) | Body: `notificationId`, `status` |
| `GET` | `/friend-requests/sent-ids` | Lấy danh sách ID người dùng đã gửi lời mời đang chờ | — |
| `GET` | `/` | Lấy danh sách thông báo của người dùng hiện tại | Query: `type` (`NotificationTypeEnum`), `page`, `size` |
| `GET` | `/unread-count` | Đếm số lượng thông báo chưa đọc | — |
| `PATCH` | `/{notificationId}/read` | Đánh dấu đã đọc một thông báo | Path: `notificationId` |
| `PATCH` | `/read-all` | Đánh dấu đã đọc toàn bộ thông báo và đồng bộ realtime | — |
| `DELETE` | `/{notificationId}` | Xóa một thông báo khỏi hộp thư cá nhân | Path: `notificationId` |
