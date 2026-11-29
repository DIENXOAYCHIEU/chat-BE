# RoomController

Base path: `/api/v1/rooms`

Controller này tạo và truy vấn phòng, quản lý thành viên, quyền, trạng thái đọc và thông tin hiển thị của phòng.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/` | Tạo phòng riêng hoặc phòng nhóm. |
| `GET` | `/?page=0&size=20` | Lấy các phòng của người dùng hiện tại. |
| `GET` | `/private` | Lấy phòng riêng. |
| `GET` | `/group` | Lấy phòng nhóm. |
| `GET` | `/search?keyword=...&page=0&size=20` | Tìm phòng của người dùng. |
| `GET` | `/{roomId}` | Xem chi tiết phòng. |
| `GET` | `/{roomId}/members` | Xem thành viên phòng. |
| `PATCH` | `/name` | Đổi tên phòng. |
| `PATCH` | `/avatar` | Tải ảnh đại diện phòng lên. |
| `PATCH` | `/background` | Tải ảnh nền phòng lên. |
| `PATCH` | `/mute` | Cập nhật trạng thái khóa nhắn tin của thành viên. |
| `PATCH` | `/members` | Thêm hoặc xóa thành viên phòng nhóm. |
| `PATCH` | `/role` | Đổi vai trò thành viên. |
| `PATCH` | `/read` | Cập nhật tin nhắn cuối cùng đã đọc. |
| `DELETE` | `/{roomId}` | Giải tán phòng nhóm. |

Các endpoint cần access token. Ảnh đại diện và ảnh nền dùng `multipart/form-data`; các thao tác còn lại gửi JSON nếu có request body. Giải tán nhóm và thay đổi thành viên/vai trò có kiểm tra quyền trong service.
