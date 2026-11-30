# NotificationController

Base path: `/api/v1/notifications`

Controller này quản lý thông báo hệ thống, lời mời kết bạn và trạng thái đã đọc của thông báo.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/admin` | Admin/Dev gửi thông báo cho người nhận cụ thể hoặc toàn hệ thống. |
| `POST` | `/friend-requests/{targetUserId}` | Gửi lời mời kết bạn. |
| `DELETE` | `/friend-requests/{targetUserId}` | Thu hồi lời mời kết bạn đã gửi. |
| `PATCH` | `/friend-requests/respond` | Chấp nhận hoặc từ chối lời mời kết bạn. |
| `GET` | `/` | Lấy danh sách thông báo của người dùng hiện tại. |
| `GET` | `/friend-requests/pending` | Lấy lời mời kết bạn đang chờ xử lý. |
| `GET` | `/friend-requests/sent-ids` | Lấy danh sách ID người dùng đã gửi lời mời kết bạn và đang chờ phản hồi. |
| `GET` | `/unread-count` | Đếm thông báo chưa đọc. |
| `PATCH` | `/{notificationId}/read` | Đánh dấu một thông báo đã đọc. |
| `PATCH` | `/read-all` | Đánh dấu tất cả thông báo đã đọc. |
| `DELETE` | `/{notificationId}` | Xóa thông báo khỏi danh sách của người dùng hiện tại. |

Các endpoint cần access token. Các thao tác tạo và phản hồi nhận JSON khi có request body. Thông báo mới và các thay đổi trạng thái được phát qua WebSocket sau khi transaction commit.
