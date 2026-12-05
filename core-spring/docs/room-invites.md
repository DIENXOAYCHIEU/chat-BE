# RoomInviteController (`/api/v1/rooms`)

Quản lý link mời công khai vào nhóm chat: tạo, liệt kê, thu hồi, xem trước và tham gia qua mã mời. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `POST` | `/{roomId}/invites` | Tạo link mời tham gia nhóm (dành cho ADMIN phòng) | Body (tùy chọn): `expiresAt`, `maxUses` |
| `GET` | `/{roomId}/invites` | Lấy danh sách link mời hiện có của phòng (ADMIN) | Path: `roomId` |
| `DELETE` | `/{roomId}/invites/{inviteId}` | Thu hồi / vô hiệu hóa một link mời (ADMIN) | Path: `roomId`, `inviteId` |
| `GET` | `/invites/{code}` | Xem trước thông tin phòng từ mã mời | Path: `code` |
| `POST` | `/invites/{code}/join` | Tham gia nhóm (vào thẳng hoặc vào hàng đợi duyệt nếu `requireApproval = true`) | Path: `code` |
