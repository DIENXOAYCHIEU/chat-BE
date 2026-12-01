# AdminUserController (`/api/v1/admin/users`)
> **Quyền hạn:** `ADMIN`, `DEV` (Riêng đổi role yêu cầu `DEV`)

## 1. Lọc & Tìm kiếm danh sách người dùng
- **Endpoint:** `GET /api/v1/admin/users?keyword=van&role=USER&isLocked=false&isDeleted=false&page=0&size=20&sortBy=createdAt&direction=DESC`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy danh sách người dùng thành công",
  "data": {
    "content": [
      {
        "id": 1,
        "username": "nguyenvana",
        "name": "Nguyễn Văn A",
        "email": "vana@example.com",
        "role": "USER",
        "isLocked": false,
        "isDeleted": false
      }
    ],
    "totalElements": 1
  }
}
```

## 2. Xem chi tiết người dùng
- **Endpoint:** `GET /api/v1/admin/users/{userId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy chi tiết người dùng thành công",
  "data": {
    "id": 1,
    "username": "nguyenvana",
    "role": "USER",
    "isLocked": false,
    "totalRoomsJoined": 12,
    "totalMessagesSent": 450,
    "violationCount": 0
  }
}
```

## 3. Khóa / Mở khóa tài khoản
- **Endpoint:** `PATCH /api/v1/admin/users/{userId}/status`
- **Request:**
```json
{
  "isLocked": true,
  "lockReason": "Gửi tin rác hàng loạt",
  "lockedUntil": "2026-12-08T22:00:00"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã khóa tài khoản người dùng",
  "data": { "id": 1, "isLocked": true, "lockReason": "Gửi tin rác hàng loạt" }
}
```

## 4. Thay đổi vai trò (`DEV` only)
- **Endpoint:** `PATCH /api/v1/admin/users/{userId}/role`
- **Request:**
```json
{
  "role": "ADMIN"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Cập nhật vai trò người dùng thành công",
  "data": { "id": 1, "role": "ADMIN" }
}
```

## 5. Cưỡng chế đăng xuất / Xóa mềm / Khôi phục tài khoản
- **Endpoints:**
  - `POST /api/v1/admin/users/{userId}/force-logout`
  - `DELETE /api/v1/admin/users/{userId}`
  - `PATCH /api/v1/admin/users/{userId}/restore`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã đăng xuất người dùng khỏi tất cả thiết bị",
  "data": null
}
```