# NotificationController (`/api/v1/notifications`)

## 1. Gửi / Thu hồi lời mời kết bạn
- **Endpoints:**
  - `POST /api/v1/notifications/friend-requests/{targetUserId}` (Gửi lời mời)
  - `DELETE /api/v1/notifications/friend-requests/{targetUserId}` (Thu hồi lời mời)
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Đã gửi lời mời kết bạn",
  "data": { "id": 30, "type": "FRIEND_REQUEST", "status": "PENDING" }
}
```

## 2. Phản hồi lời mời kết bạn
- **Endpoint:** `PATCH /api/v1/notifications/friend-requests/respond`
- **Request:**
```json
{
  "notificationId": 30,
  "status": "ACCEPTED"
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Phản hồi lời mời kết bạn thành công",
  "data": { "id": 30, "status": "ACCEPTED" }
}
```

## 3. Lấy danh sách thông báo / Lời mời đã gửi / Số chưa đọc
- **Endpoints:**
  - `GET /api/v1/notifications?type=SYSTEM&page=0&size=20`
  - `GET /api/v1/notifications/friend-requests/sent-ids` -> `data: [2, 5, 8]`
  - `GET /api/v1/notifications/unread-count` -> `data: {"unreadCount": 4}`

## 4. Đánh dấu đã đọc / Xóa thông báo
- **Endpoints:**
  - `PATCH /api/v1/notifications/{notificationId}/read`
  - `PATCH /api/v1/notifications/read-all`
  - `DELETE /api/v1/notifications/{notificationId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã đánh dấu tất cả thông báo là đã đọc",
  "data": null
}
```