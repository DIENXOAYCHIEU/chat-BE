# AuthController

Base path: `/api/v1/auth`

Controller này xử lý đăng ký, đăng nhập, làm mới token, đăng xuất và khôi phục mật khẩu.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/register` | Tạo tài khoản, trả access token và đặt refresh token vào cookie HTTP-only. |
| `POST` | `/login` | Xác thực tài khoản, trả access token và cookie refresh token. |
| `POST` | `/refresh` | Đọc refresh token từ cookie và cấp cặp token mới. |
| `GET` | `/me` | Lấy thông tin người dùng đang đăng nhập. |
| `POST` | `/logout` | Thu hồi refresh token và xóa cookie. |
| `POST` | `/password/forgot` | Khởi tạo quy trình quên mật khẩu. |
| `POST` | `/password/reset` | Đặt lại mật khẩu bằng mã xác nhận. |

Đăng ký, đăng nhập và đặt lại mật khẩu nhận JSON. `/me` và `/logout` cần access token; refresh token được gửi tự động qua cookie.
