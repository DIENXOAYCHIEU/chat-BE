# RoomController

Base path: `/api/v1/rooms`

Controller này tạo và truy vấn phòng, quản lý trạng thái khóa nhắn tin, trạng thái đã đọc, thông tin hiển thị và giải tán phòng nhóm.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/` | Tạo phòng riêng hoặc phòng nhóm. |
| `GET` | `/?page=0&size=20` | Lấy các phòng của người dùng hiện tại. |
| `GET` | `/private?page=0&size=20` | Lấy phòng riêng có phân trang. |
| `GET` | `/group?page=0&size=20` | Lấy phòng nhóm có phân trang. |
| `GET` | `/search?keyword=...&page=0&size=20` | Tìm phòng của người dùng. |
| `GET` | `/{roomId}` | Xem chi tiết phòng. |
| `PATCH` | `/name` | Đổi tên phòng. |
| `PATCH` | `/avatar` | Tải ảnh đại diện phòng lên. |
| `PATCH` | `/background` | Tải ảnh nền phòng lên. |
| `PATCH` | `/mute` | Cập nhật trạng thái khóa nhắn tin của thành viên trong nhóm. |
| `DELETE` | `/{roomId}` | Giải tán phòng nhóm. |
| `PATCH` | `/read` | Cập nhật tin nhắn cuối cùng đã đọc. |

Các endpoint cần access token. Ảnh đại diện và ảnh nền dùng `multipart/form-data` (kèm tham số `roomId` và file `avatar` hoặc `background`); các thao tác còn lại gửi JSON nếu có request body. Giải tán nhóm và khóa nhắn tin thành viên kiểm tra quyền `ADMIN` trong service.

Việc xem danh sách thành viên, mời/xóa thành viên, phản hồi lời mời vào nhóm và đổi vai trò được xử lý tại [RoomMemberController](room-members.md).
