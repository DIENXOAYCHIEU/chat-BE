# AdminNotificationController (`/api/v1/admin/notifications`)
> **Quyền hạn:** `ADMIN`, `DEV`

## 1. Gửi thông báo hệ thống
- **Endpoint:** `POST /api/v1/admin/notifications`
- **Request (`AdminNotificationCreateRequest`):**
```json
{
  "title": "Bảo trì hệ thống",
  "content": "Hệ thống sẽ bảo trì từ 00:00 đến 02:00 ngày 05/12/2026.",
  "targetType": "ALL",
  "type": "ADMIN_ANNOUNCEMENT",
  "recipientIds": []
}
```
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Gửi thông báo hệ thống thành công",
  "data": { "id": 50, "type": "SYSTEM", "title": "Bảo trì hệ thống" }
}
```

## 2. Xem lịch sử thông báo hệ thống đã gửi
- **Endpoint:** `GET /api/v1/admin/notifications?keyword=bảo trì&page=0&size=20`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy lịch sử thông báo hệ thống thành công",
  "data": {
    "content": [
      {
        "broadcastId": 50,
        "title": "Bảo trì hệ thống",
        "targetScope": "ALL",
        "totalRecipients": 1250,
        "readCount": 890,
        "createdByUsername": "admin01"
      }
    ],
    "totalElements": 1
  }
}
```

## 3. Thu hồi thông báo hệ thống đã gửi
- **Endpoint:** `DELETE /api/v1/admin/notifications/{broadcastId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã thu hồi thông báo hệ thống",
  "data": null
}
```