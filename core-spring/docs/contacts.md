# ContactController (`/api/v1/contacts`)

## 1. Thêm liên hệ vào danh bạ
- **Endpoint:** `POST /api/v1/contacts`
- **Request:**
```json
{
  "targetUserId": 2,
  "nickname": "Bạn thân"
}
```
- **Response (`201 Created`):**
```json
{
  "status": 201,
  "message": "Thêm liên hệ thành công",
  "data": {
    "contactUserId": 2,
    "username": "tranvanb",
    "nickname": "Bạn thân",
    "isFriend": false,
    "isBlocked": false,
    "isFavorite": false
  }
}
```

## 2. Lấy danh sách danh bạ / bạn bè / yêu thích / đã chặn / tìm kiếm
- **Endpoints:**
  - `GET /api/v1/contacts?page=0&size=20`
  - `GET /api/v1/contacts/friends?page=0&size=20`
  - `GET /api/v1/contacts/friends/favorites?page=0&size=20`
  - `GET /api/v1/contacts/blocked?page=0&size=20`
  - `GET /api/v1/contacts/search?keyword=van&page=0&size=20`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy danh sách danh bạ thành công",
  "data": {
    "content": [
      { "contactUserId": 2, "username": "tranvanb", "nickname": "Bạn thân", "isFriend": true }
    ],
    "totalElements": 1
  }
}
```

## 3. Xem chi tiết liên hệ
- **Endpoint:** `GET /api/v1/contacts/{targetUserId}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Thành công",
  "data": { "contactUserId": 2, "username": "tranvanb", "nickname": "Bạn thân", "isFriend": true }
}
```

## 4. Cập nhật trạng thái Chặn / Bạn bè / Yêu thích
- **Endpoints:**
  - `PATCH /api/v1/contacts/block` -> `{"targetUserId": 2, "isBlocked": true}`
  - `PATCH /api/v1/contacts/friend` -> `{"targetUserId": 2, "isFriend": false}`
  - `PATCH /api/v1/contacts/favorite` -> `{"targetUserId": 2, "isFavorite": true}`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Đã chặn người dùng",
  "data": { "contactUserId": 2, "isBlocked": true }
}
```

## 5. Xóa mềm & Khôi phục liên hệ
- **Endpoints:** `DELETE /api/v1/contacts/{targetUserId}` | `PATCH /api/v1/contacts/{targetUserId}/restore`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Xóa liên hệ thành công",
  "data": null
}
```