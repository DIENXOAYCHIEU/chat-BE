# UserController

Base path: `/api/v1/users`

Controller này cung cấp tìm kiếm người dùng và cập nhật hồ sơ cá nhân.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `GET` | `/search?keyword=...&page=0&size=20` | Tìm người dùng theo từ khóa, có phân trang. |
| `PUT` | `/profile` | Cập nhật tên, số điện thoại và tiểu sử. |
| `PATCH` | `/password` | Đổi mật khẩu hiện tại. |
| `PATCH` | `/avatar` | Tải ảnh đại diện mới lên. |
| `PATCH` | `/background` | Tải ảnh bìa mới lên. |

Các endpoint cần access token. `/profile` và `/password` nhận JSON; cập nhật ảnh dùng `multipart/form-data`, lần lượt với trường file `avatar` hoặc `background`.
