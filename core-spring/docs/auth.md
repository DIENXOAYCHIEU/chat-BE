# AuthController (`/api/v1/auth`)

Xác thực tài khoản, cấp/xoay vòng JWT và quản lý mật khẩu qua OTP email.

## Endpoints

| Method | Endpoint | Quyền | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/register` | Public | Đăng ký tài khoản mới và gửi OTP xác thực email | `username`, `email`, `phone`, `password`, `name` |
| `POST` | `/verify-email` | Public | Xác thực OTP email, kích hoạt tài khoản và trả token | `email`, `otp` (6 chữ số) -> `LoginResponse` + cookie `refreshToken` |
| `POST` | `/resend-verification` | Public | Gửi lại OTP xác thực email đăng ký | `email` |
| `POST` | `/login` | Public | Đăng nhập bằng email và mật khẩu | `email`, `password` -> `LoginResponse` + cookie `refreshToken` |
| `POST` | `/refresh` | Cookie | Xoay vòng Refresh Token và cấp Access Token mới | Cookie `refreshToken` |
| `GET` | `/me` | Bearer | Lấy hồ sơ người dùng đang đăng nhập | — |
| `POST` | `/logout` | Bearer | Đăng xuất, thu hồi Refresh Token và xóa cookie | — |
| `POST` | `/password/forgot` | Public | Gửi mã OTP đặt lại mật khẩu qua email | `email` |
| `POST` | `/password/reset` | Public | Xác thực OTP và đặt lại mật khẩu mới | `email`, `otp`, `password`, `confirmed` |
| `POST` | `/password/set/otp` | Bearer | Gửi OTP thiết lập mật khẩu lần đầu cho tài khoản hiện tại | — |
| `POST` | `/password/set` | Bearer | Xác thực OTP và thiết lập mật khẩu lần đầu | `email`, `otp`, `password`, `confirmed` |

## Lưu ý
- Refresh Token được lưu trong `HttpOnly` cookie `refreshToken` (`path=/api/v1/auth`).
- Gửi lại OTP có thời gian chờ chống spam (cooldown 60 giây).
