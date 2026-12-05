# UserController (`/api/v1/users`)

Tìm kiếm người dùng, cập nhật hồ sơ cá nhân, đổi mật khẩu và tải lên ảnh đại diện/ảnh bìa. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/search` | Tìm kiếm người dùng theo tên, username hoặc email | Query: `keyword`, `page`, `size` (mặc định `20`) |
| `PUT` | `/profile` | Cập nhật thông tin hồ sơ cá nhân | Body: `name`, `bio` |
| `PATCH` | `/password` | Đổi mật khẩu khi đã đăng nhập | Body: `oldPassword`, `newPassword` |
| `PATCH` | `/avatar` | Tải lên và cập nhật ảnh đại diện mới | `multipart/form-data`: `avatar` (`MultipartFile`) |
| `PATCH` | `/background` | Tải lên và cập nhật ảnh bìa mới | `multipart/form-data`: `background` (`MultipartFile`) |

## Lưu ý
- Ảnh tải lên được kiểm tra kích thước (tối đa 5MB), `Content-Type` và magic bytes (JPG, PNG, WEBP) trước khi lưu vào `/uploads/`.
