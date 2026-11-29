# MessageController

Base path: `/api/v1/messages`

Controller này gửi, truy vấn, tìm kiếm và thu hồi tin nhắn.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/` | Gửi tin nhắn văn bản hoặc tin nhắn có tệp đính kèm. |
| `GET` | `/room/{roomId}?page=0&size=20` | Lấy tin nhắn trong phòng theo trang. |
| `GET` | `/room/{roomId}/search?keyword=...&page=0&size=20` | Tìm tin nhắn trong phòng. |
| `DELETE` | `/{messageId}` | Thu hồi tin nhắn nếu người gọi là người gửi hoặc quản trị viên phòng. |

`POST /` nhận JSON cho tin nhắn văn bản hoặc `multipart/form-data` cho tin nhắn có media. Với multipart, trường `fileUrl` là file; các trường khác gồm `roomId`, `type`, `content` và `replyToId`.

Sau khi transaction lưu thành công, tin nhắn mới và tin nhắn bị thu hồi được phát qua WebSocket. Xem [hướng dẫn WebSocket](websocket.md) để biết các kênh subscribe.
