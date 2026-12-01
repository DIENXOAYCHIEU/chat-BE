# AuthController (`/api/v1/auth`)

## 1. Đăng ký tài khoản
- **Endpoint:** `POST /api/v1/auth/register`
- **Auth:** Public (Trả về HttpOnly Cookie `refreshToken`)
- **Request:**
```json
{
  "username": "nguyenvana",
  "email": "vana@example.com",
  "phone": "0901234567",
  "password": "Password@123",
  "name": "Nguyễn Văn A"
}
```
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Đăng ký thành công",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "user": { "id": 1, "username": "nguyenvana", "name": "Nguyễn Văn A", "role": "USER" }
  }
}
```

## 2. Đăng nhập
- **Endpoint:** `POST /api/v1/auth/login`
- **Auth:** Public (Trả về HttpOnly Cookie `refreshToken`)
- **Request:**
```json
{
  "email": "vana@example.com",
  "password": "Password@123"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đăng nhập thành công",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "user": { "id": 1, "username": "nguyenvana", "name": "Nguyễn Văn A", "role": "USER" }
  }
}
```

## 3. Làm mới Access Token
- **Endpoint:** `POST /api/v1/auth/refresh`
- **Auth:** Cookie `refreshToken`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Làm mới token thành công",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "user": { "id": 1, "username": "nguyenvana", "name": "Nguyễn Văn A", "role": "USER" }
  }
}
```

## 4. Lấy thông tin cá nhân hiện tại
- **Endpoint:** `GET /api/v1/auth/me`
- **Auth:** Bearer Token
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Thành công",
  "data": {
    "id": 1,
    "username": "nguyenvana",
    "email": "vana@example.com",
    "phone": "0901234567",
    "name": "Nguyễn Văn A",
    "avatar": "/uploads/avt.jpg",
    "role": "USER"
  }
}
```

## 5. Đăng xuất
- **Endpoint:** `POST /api/v1/auth/logout`
- **Auth:** Bearer Token (Xóa Cookie `refreshToken`)
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đăng xuất thành công",
  "data": null
}
```

## 6. Quên mật khẩu (Gửi OTP)
- **Endpoint:** `POST /api/v1/auth/password/forgot`
- **Auth:** Public
- **Request:**
```json
{
  "email": "vana@example.com"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Mã OTP đã được gửi tới email của bạn",
  "data": null
}
```

## 7. Đặt lại mật khẩu
- **Endpoint:** `POST /api/v1/auth/password/reset`
- **Auth:** Public
- **Request:**
```json
{
  "email": "vana@example.com",
  "otp": "123456",
  "newPassword": "NewPassword@123"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đặt lại mật khẩu thành công",
  "data": null
}
```