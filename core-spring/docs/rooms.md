# RoomController (`/api/v1/rooms`)

Tạo, truy vấn, cập nhật thông tin phòng trò chuyện (1-1 và nhóm), cài đặt thông báo, trạng thái đã đọc và giải tán nhóm. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `POST` | `/` | Tạo phòng 1-1 (`PRIVATE`) hoặc phòng nhóm (`GROUP`) | Body: `name`, `type`, `memberIds`, `requireApproval` |
| `GET` | `/` | Lấy danh sách phòng chat của người dùng hiện tại | Query: `page`, `size` |
| `GET` | `/private` | Lấy danh sách phòng chat 1-1 (`PRIVATE`) | Query: `page`, `size` |
| `GET` | `/group` | Lấy danh sách phòng chat nhóm (`GROUP`) | Query: `page`, `size` |
| `GET` | `/search` | Tìm kiếm phòng chat theo từ khóa | Query: `keyword`, `page`, `size` |
| `GET` | `/{roomId}` | Xem chi tiết thông tin phòng chat | Path: `roomId` |
| `PATCH` | `/name` | Đổi tên phòng chat nhóm | Body: `roomId`, `name` |
| `PATCH` | `/avatar` | Cập nhật ảnh đại diện phòng nhóm | `multipart/form-data`: `roomId`, `avatar` |
| `PATCH` | `/background` | Cập nhật ảnh bìa phòng chat | `multipart/form-data`: `roomId`, `background` |
| `PATCH` | `/approval` | Bật/tắt chế độ duyệt thành viên khi vào qua link mời | Body: `roomId`, `requireApproval` |
| `PATCH` | `/mute` | Khóa/mở khóa quyền nhắn tin của thành viên trong nhóm (ADMIN) | Body: `roomId`, `targetUserId`, `isMuted`, `mutedUntil` |
| `PATCH` | `/{roomId}/notifications` | Người dùng tự tắt/bật thông báo cho phòng hiện tại | Body: `muted`, `mutedUntil` |
| `PATCH` | `/{roomId}/read` | Đánh dấu đã đọc tin nhắn và thông báo của phòng | Body: `lastReadMessageId` |
| `GET` | `/{roomId}/attachments` | Lấy kho media, tệp đính kèm hoặc liên kết trong phòng | Query: `type` (`IMAGE`, `VIDEO`, `AUDIO`, `FILE`, `MEDIA`, `LINK`), `page`, `size` |
| `DELETE` | `/{roomId}` | Giải tán phòng chat nhóm | Path: `roomId` |
