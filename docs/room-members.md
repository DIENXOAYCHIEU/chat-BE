# RoomMemberController

Base path: `/api/v1/rooms`

Controller này quản lý thành viên và phân quyền trong phòng trò chuyện.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/{roomId}/members` | Lấy danh sách thành viên của phòng. |
| `PATCH` | `/members/add` | Gửi lời mời tham gia nhóm tới danh sách người dùng (`addMemberIds`). |
| `PATCH` | `/members/remove` | Xóa thành viên khỏi nhóm hoặc tự rời nhóm (`removeMemberIds`). |
| `PATCH` | `/members/respond` | Phản hồi lời mời vào nhóm (`ACCEPTED` hoặc `REJECTED`). |
| `PATCH` | `/role` | Đổi vai trò thành viên (`ADMIN` / `MEMBER`). |

Các endpoint cần access token và nhận JSON nếu có request body.

- `PATCH /members/add` tạo thông báo `GROUP_INVITE` ở trạng thái `PENDING` và gửi qua WebSocket cho người được mời; thành viên chỉ được thêm vào phòng sau khi chấp nhận qua `PATCH /members/respond`.
- `PATCH /members/remove` yêu cầu quyền `ADMIN` nếu xóa thành viên khác; thành viên tự rời nhóm vẫn cần đảm bảo nhóm còn ít nhất một `ADMIN` nếu còn thành viên khác.
- `PATCH /role` chỉ áp dụng cho phòng nhóm và yêu cầu quyền `ADMIN`.
