# RoomPinController (`/api/v1/rooms/{roomId}/pins`)

Ghim, bỏ ghim và xem danh sách tin nhắn đã ghim trong phòng chat. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Lấy danh sách tin nhắn đang ghim của phòng | Path: `roomId` |
| `POST` | `/{messageId}` | Ghim một tin nhắn lên đầu phòng chat | Path: `roomId`, `messageId` |
| `DELETE` | `/{messageId}` | Bỏ ghim tin nhắn khỏi phòng chat | Path: `roomId`, `messageId` |
