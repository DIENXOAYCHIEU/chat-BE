# RoomMemberController (`/api/v1/rooms`)

## 1. Lấy danh sách thành viên phòng
- **Endpoint:** `GET /api/v1/rooms/{roomId}/members`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy danh sách thành viên thành công",
  "data": [
    { "userId": 1, "username": "nguyenvana", "name": "Nguyễn Văn A", "role": "ADMIN" }
  ]
}
```

## 2. Mời thêm thành viên / Xóa thành viên khỏi nhóm
- **Endpoints:**
  - `PATCH /api/v1/rooms/members/add`
  - `PATCH /api/v1/rooms/members/remove`
- **Request:**
```json
{
  "roomId": 10,
  "memberIds": [4, 5]
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã gửi lời mời tham gia nhóm",
  "data": { "id": 10, "name": "Nhóm Dự Án" }
}
```

## 3. Phản hồi lời mời vào nhóm
- **Endpoint:** `PATCH /api/v1/rooms/members/respond`
- **Request:**
```json
{
  "notificationId": 25,
  "status": "ACCEPTED"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Phản hồi lời mời vào nhóm thành công",
  "data": { "id": 25, "status": "ACCEPTED" }
}
```

## 4. Phân quyền thành viên trong nhóm
- **Endpoint:** `PATCH /api/v1/rooms/role`
- **Request:**
```json
{
  "roomId": 10,
  "targetUserId": 2,
  "role": "MODERATOR"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Cập nhật vai trò thành viên thành công",
  "data": { "userId": 2, "role": "MODERATOR" }
}
```