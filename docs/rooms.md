# RoomController (`/api/v1/rooms`)

## 1. Tạo phòng trò chuyện (1-1 hoặc Nhóm)
- **Endpoint:** `POST /api/v1/rooms`
- **Request:**
```json
{
  "name": "Nhóm Dự Án",
  "type": "GROUP",
  "memberIds": [2, 3]
}
```
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Tạo phòng trò chuyện thành công",
  "data": {
    "id": 10,
    "name": "Nhóm Dự Án",
    "type": "GROUP",
    "unreadCount": 0,
    "members": [
      { "userId": 1, "username": "nguyenvana", "role": "ADMIN" },
      { "userId": 2, "username": "tranvanb", "role": "MEMBER" }
    ]
  }
}
```

## 2. Lấy danh sách phòng & Tìm kiếm phòng
- **Endpoints:**
  - `GET /api/v1/rooms?page=0&size=20`
  - `GET /api/v1/rooms/private?page=0&size=20`
  - `GET /api/v1/rooms/group?page=0&size=20`
  - `GET /api/v1/rooms/search?keyword=Dự Án&page=0&size=20`
  - `GET /api/v1/rooms/{roomId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy danh sách phòng thành công",
  "data": {
    "content": [
      { "id": 10, "name": "Nhóm Dự Án", "type": "GROUP", "unreadCount": 3 }
    ],
    "totalElements": 1
  }
}
```

## 3. Cập nhật tên / ảnh đại diện / ảnh bìa phòng
- **Endpoints:**
  - `PATCH /api/v1/rooms/name` -> `{"roomId": 10, "name": "Tên Mới"}`
  - `PATCH /api/v1/rooms/avatar` (`multipart/form-data`: `roomId`, `avatar`)
  - `PATCH /api/v1/rooms/background` (`multipart/form-data`: `roomId`, `background`)
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Cập nhật tên phòng thành công",
  "data": { "id": 10, "name": "Tên Mới" }
}
```

## 4. Tắt thông báo / Đánh dấu đã đọc / Giải tán nhóm
- **Endpoints:**
  - `PATCH /api/v1/rooms/mute` -> `{"roomId": 10, "isMuted": true, "mutedUntil": "2026-12-02T10:00:00"}`
  - `PATCH /api/v1/rooms/read` -> `{"roomId": 10, "lastReadMessageId": 150}`
  - `DELETE /api/v1/rooms/{roomId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Cập nhật trạng thái đã đọc thành công",
  "data": { "userId": 1, "lastReadMessageId": 150 }
}
```