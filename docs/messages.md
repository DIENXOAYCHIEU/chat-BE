# MessageController (`/api/v1/messages`)

## 1. Gửi tin nhắn văn bản
- **Endpoint:** `POST /api/v1/messages` (`application/json`)
- **Request:**
```json
{
  "roomId": 10,
  "type": "TEXT",
  "content": "Chào cả nhóm!",
  "replyToId": null
}
```
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Gửi tin nhắn thành công",
  "data": {
    "id": 101,
    "roomId": 10,
    "senderId": 1,
    "senderName": "Nguyễn Văn A",
    "type": "TEXT",
    "content": "Chào cả nhóm!",
    "createdAt": "2026-12-01T22:30:00"
  }
}
```

## 2. Gửi tin nhắn đính kèm tệp (Ảnh / Video / File)
- **Endpoint:** `POST /api/v1/messages` (`multipart/form-data`)
- **Form Fields:** `roomId`, `type` (`IMAGE`/`FILE`), `content`, `file` (MultipartFile)
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Gửi tin nhắn thành công",
  "data": {
    "id": 102,
    "roomId": 10,
    "type": "IMAGE",
    "fileUrl": "/uploads/photo.png"
  }
}
```

## 3. Lấy lịch sử tin nhắn & Tìm kiếm tin nhắn trong phòng
- **Endpoints:**
  - `GET /api/v1/messages/room/{roomId}?page=0&size=20`
  - `GET /api/v1/messages/room/{roomId}/search?keyword=chào&page=0&size=20`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy danh sách tin nhắn thành công",
  "data": {
    "content": [
      { "id": 101, "senderName": "Nguyễn Văn A", "content": "Chào cả nhóm!", "isDeleted": false }
    ],
    "totalElements": 1
  }
}
```

## 4. Thu hồi tin nhắn
- **Endpoint:** `DELETE /api/v1/messages/{messageId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Thu hồi tin nhắn thành công",
  "data": { "id": 101, "content": "Tin nhắn đã bị thu hồi", "isDeleted": true }
}
```