# AdminRoomController (`/api/v1/admin/rooms`)

Tra cứu toàn bộ phòng chat trên hệ thống, xem chi tiết thành viên và khóa/mở khóa phòng chat. Yêu cầu vai trò `ADMIN` hoặc `DEV`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Lọc và tìm kiếm phòng chat theo từ khóa, loại phòng, trạng thái khóa, số thành viên | Query: `keyword`, `type`, `isLocked`, `minMembers`, `maxMembers`, `page`, `size`, `sortBy`, `direction` |
| `GET` | `/{roomId}` | Xem chi tiết phòng chat (thành viên, số tin nhắn, cảnh báo chờ xử lý) | Path: `roomId` |
| `PATCH` | `/{roomId}/lock` | Khóa hoặc mở khóa phòng chat | Body: `isLocked`, `reason` |
