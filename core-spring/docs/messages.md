# MessageController (`/api/v1/messages`)

Gửi tin nhắn (văn bản/tệp đính kèm), truy vấn, tìm kiếm, chỉnh sửa, thả cảm xúc, chuyển tiếp và thu hồi tin nhắn. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `POST` | `/` | Gửi tin nhắn văn bản (`application/json`) | Body: `roomId`, `type`, `content`, `replyToId`, `mentionedUserIds` |
| `POST` | `/` | Gửi tin nhắn kèm tệp (`multipart/form-data`) | Form: `roomId`, `type` (`IMAGE`/`VIDEO`/`AUDIO`/`FILE`), `content`, `fileUrl` (`MultipartFile`), `replyToId`, `mentionedUserIds` |
| `GET` | `/room/{roomId}` | Lấy lịch sử tin nhắn trong phòng (có phân trang) | Query: `page`, `size` |
| `GET` | `/room/{roomId}/search` | Tìm kiếm tin nhắn văn bản theo từ khóa trong phòng | Query: `keyword`, `page`, `size` |
| `PATCH` | `/{messageId}` | Chỉnh sửa nội dung tin nhắn văn bản trong thời hạn cho phép | Body: `content`, `mentionedUserIds` |
| `POST` | `/{messageId}/reactions` | Thả hoặc gỡ biểu tượng cảm xúc trên tin nhắn | Body: `emoji` |
| `POST` | `/{messageId}/forward` | Chuyển tiếp tin nhắn sang một hoặc nhiều phòng đích | Body: `targetRoomIds` |
| `DELETE` | `/{messageId}` | Thu hồi (xóa mềm) tin nhắn và phát sự kiện realtime | Path: `messageId` |

## Lưu ý
- Tin nhắn được quét từ khóa cấm đồng bộ trước khi lưu và đẩy sang Redis Stream để worker AI chấm điểm bất đồng bộ.
- Người gửi được sửa/thu hồi trong thời hạn cho phép; `ADMIN` phòng có thể thu hồi tin nhắn bất kỳ lúc nào.
