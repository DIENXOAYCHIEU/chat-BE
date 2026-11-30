# AuthController

Base path: `/api/v1/auth`

Controller này xử lý đăng ký, đăng nhập, làm mới token, đăng xuất và khôi phục mật khẩu.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/register` | Tạo tài khoản, trả access token và đặt `refreshToken` vào cookie HTTP-only. |
| `POST` | `/login` | Xác thực tài khoản, trả access token và cookie `refreshToken`. |
| `POST` | `/refresh` | Đọc `refreshToken` từ cookie và cấp cặp token mới. |
| `GET` | `/me` | Lấy thông tin người dùng đang đăng nhập. |
| `POST` | `/logout` | Thu hồi refresh token và xóa cookie `refreshToken`. |
| `POST` | `/password/forgot` | Khởi tạo quy trình quên mật khẩu (gửi OTP). |
| `POST` | `/password/reset` | Đặt lại mật khẩu bằng mã OTP. |

Đăng ký, đăng nhập, quên mật khẩu và đặt lại mật khẩu nhận JSON. `/me` và `/logout` cần access token; `/refresh` đọc refresh token tự động từ cookie `refreshToken`.
