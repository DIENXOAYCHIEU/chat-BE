# NotificationController

Base path: `/api/v1/notifications`

Controller này quản lý thông báo hệ thống, lời mời kết bạn và trạng thái đã đọc của thông báo.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/admin` | Admin/Dev gửi thông báo cho người nhận cụ thể (`SPECIFIC`) hoặc toàn hệ thống (`ALL`). |
| `POST` | `/friend-requests/{targetUserId}` | Gửi lời mời kết bạn. |
| `DELETE` | `/friend-requests/{targetUserId}` | Thu hồi lời mời kết bạn đã gửi. |
| `PATCH` | `/friend-requests/respond` | Chấp nhận hoặc từ chối lời mời kết bạn (`ACCEPTED` / `REJECTED`). |
| `GET` | `/?type=...&page=0&size=20` | Lấy danh sách thông báo của người dùng hiện tại, có phân trang và hỗ trợ lọc theo `type`. |
| `GET` | `/friend-requests/sent-ids` | Lấy danh sách ID người dùng đã gửi lời mời kết bạn và đang chờ phản hồi. |
| `GET` | `/unread-count` | Đếm số thông báo chưa đọc. |
| `PATCH` | `/{notificationId}/read` | Đánh dấu một thông báo là đã đọc. |
| `PATCH` | `/read-all` | Đánh dấu tất cả thông báo là đã đọc. |
| `DELETE` | `/{notificationId}` | Xóa thông báo khỏi danh sách của người dùng hiện tại. |

Các endpoint cần access token. Tham số `type` của `GET /` là tùy chọn, nhận giá trị `NotificationTypeEnum` (`FRIEND_REQUEST`, `FRIEND_ACCEPTED`, `GROUP_INVITE`, `NEW_MESSAGE`, `MENTION`, `ADMIN_ANNOUNCEMENT`, `SYSTEM`). Các thao tác tạo và phản hồi nhận JSON khi có request body. Thông báo mới và các thay đổi trạng thái được phát qua WebSocket sau khi transaction commit.
