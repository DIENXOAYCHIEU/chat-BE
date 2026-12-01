# UserController (`/api/v1/users`)

## 1. Tìm kiếm người dùng
- **Endpoint:** `GET /api/v1/users/search?keyword=vana&page=0&size=20`
- **Auth:** Bearer Token
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Tìm kiếm người dùng thành công",
  "data": {
    "content": [
      { "id": 2, "username": "tranvanb", "name": "Trần Văn B", "avatar": null }
    ],
    "totalElements": 1,
    "totalPages": 1
  }
}
```

## 2. Cập nhật hồ sơ cá nhân
- **Endpoint:** `PUT /api/v1/users/profile`
- **Auth:** Bearer Token
- **Request:**
```json
{
  "name": "Nguyễn Văn A (Updated)",
  "bio": "Hello world"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Cập nhật thông tin cá nhân thành công",
  "data": { "id": 1, "name": "Nguyễn Văn A (Updated)", "bio": "Hello world" }
}
```

## 3. Đổi mật khẩu
- **Endpoint:** `PATCH /api/v1/users/password`
- **Auth:** Bearer Token
- **Request:**
```json
{
  "oldPassword": "Password@123",
  "newPassword": "NewPassword@456"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đổi mật khẩu thành công",
  "data": { "id": 1, "username": "nguyenvana" }
}
```

## 4. Cập nhật ảnh đại diện / ảnh bìa
- **Endpoint:** `PATCH /api/v1/users/avatar` | `PATCH /api/v1/users/background`
- **Content-Type:** `multipart/form-data` (field: `avatar` hoặc `background`)
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Cập nhật ảnh đại diện thành công",
  "data": { "id": 1, "avatar": "/uploads/new_avt.jpg" }
}
```