# RoomMemberController (`/api/v1/rooms`)

Quản lý thành viên phòng chat, lời mời trực tiếp vào nhóm, hàng đợi xét duyệt và phân quyền trong nhóm. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/{roomId}/members` | Lấy danh sách thành viên chính thức (`APPROVED`) | Path: `roomId` |
| `GET` | `/{roomId}/members/pending` | Lấy hàng đợi yêu cầu tham gia (`PENDING`, dành cho ADMIN) | Path: `roomId` |
| `PATCH` | `/members/add` | Gửi lời mời trực tiếp người dùng vào nhóm | Body: `roomId`, `memberIds` |
| `PATCH` | `/members/remove` | Xóa thành viên khỏi nhóm hoặc tự rời nhóm | Body: `roomId`, `memberIds` |
| `PATCH` | `/members/respond` | Phản hồi lời mời trực tiếp vào nhóm (`ACCEPTED`/`REJECTED`) | Body: `notificationId`, `status` |
| `PATCH` | `/members/approval` | Duyệt hoặc từ chối yêu cầu tham gia nhóm đang chờ | Body: `roomId`, `targetUserId`, `status` |
| `DELETE` | `/{roomId}/members/pending` | Người dùng tự hủy yêu cầu tham gia đang chờ duyệt | Path: `roomId` |
| `PATCH` | `/role` | Thay đổi vai trò thành viên (`ADMIN`/`MEMBER`) | Body: `roomId`, `targetUserId`, `role` |
