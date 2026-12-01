# AdminModerationController (`/api/v1/admin/moderation`)
> **Quyền hạn:** `ADMIN`, `DEV`

## 1. Lấy danh sách cảnh báo vi phạm từ AI
- **Endpoint:** `GET /api/v1/admin/moderation/alerts?status=PENDING&targetType=MESSAGE&category=SPAM&page=0&size=20`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy danh sách cảnh báo kiểm duyệt thành công",
  "data": {
    "content": [
      {
        "id": 5,
        "targetType": "MESSAGE",
        "targetId": 101,
        "offenderUserId": 2,
        "offenderUsername": "tranvanb",
        "roomId": 10,
        "category": "SPAM",
        "aiConfidenceScore": 0.94,
        "aiSummary": "Chứa đường dẫn quảng cáo cờ bạc",
        "flaggedContent": "Click link nhận thưởng...",
        "status": "PENDING"
      }
    ],
    "totalElements": 1
  }
}
```

## 2. Xem chi tiết cảnh báo & Ngữ cảnh tin nhắn
- **Endpoint:** `GET /api/v1/admin/moderation/alerts/{alertId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy chi tiết cảnh báo thành công",
  "data": {
    "alert": { "id": 5, "category": "SPAM", "status": "PENDING" },
    "offenderPriorViolations": 1,
    "surroundingMessages": [
      { "id": 100, "senderName": "Nguyễn Văn A", "content": "Mọi người họp nhé" },
      { "id": 101, "senderName": "Trần Văn B", "content": "Click link nhận thưởng..." }
    ]
  }
}
```

## 3. Xử lý cảnh báo AI (Xác nhận & Phạt / Bỏ qua)
- **Endpoint:** `PATCH /api/v1/admin/moderation/alerts/{alertId}/resolve`
- **Request:**
```json
{
  "status": "CONFIRMED",
  "action": "DELETE_MESSAGE",
  "adminNote": "Đã gỡ tin nhắn quảng cáo",
  "lockUntil": null
}
```
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã xử lý cảnh báo kiểm duyệt",
  "data": { "id": 5, "status": "CONFIRMED", "actionTaken": "DELETE_MESSAGE" }
}
```

## 4. Gỡ tin nhắn vi phạm / Khóa phòng chat trực tiếp
- **Endpoints:**
  - `DELETE /api/v1/admin/moderation/messages/{messageId}`
  - `PATCH /api/v1/admin/moderation/rooms/{roomId}/lock` -> `{"isLocked": true, "reason": "Phòng phát tán nội dung cấm"}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã khóa phòng trò chuyện",
  "data": null
}
```

## 5. Quản lý từ khóa cấm (Banned Words)
- **Endpoints:**
  - `GET /api/v1/admin/moderation/banned-words?keyword=&page=0&size=20`
  - `POST /api/v1/admin/moderation/banned-words`
  - `DELETE /api/v1/admin/moderation/banned-words/{wordId}`
- **Request (`POST`):**
```json
{
  "keyword": "cờ bạc",
  "category": "SCAM",
  "autoBlock": true
}
```
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Đã thêm từ khóa cấm",
  "data": { "id": 1, "keyword": "cờ bạc", "category": "SCAM", "autoBlock": true }
}
```