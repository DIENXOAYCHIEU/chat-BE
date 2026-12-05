# AdminModerationController (`/api/v1/admin/moderation`)

Xử lý cảnh báo vi phạm (từ AI hoặc báo cáo người dùng), gỡ tin nhắn, khóa phòng và quản lý từ khóa cấm. Yêu cầu vai trò `ADMIN` hoặc `DEV`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/alerts` | Lọc danh sách cảnh báo vi phạm | Query: `status`, `targetType`, `category`, `page`, `size` |
| `GET` | `/alerts/{alertId}` | Xem chi tiết cảnh báo, số lần vi phạm trước đó và tin nhắn ngữ cảnh | Path: `alertId` |
| `PATCH` | `/alerts/{alertId}/resolve` | Kết luận cảnh báo (`CONFIRMED`/`DISMISSED`) và thực thi xử phạt | Body: `status`, `action` (`NONE`/`WARN_USER`/`DELETE_MESSAGE`/`LOCK_USER`/`LOCK_ROOM`), `adminNote`, `lockUntil` |
| `DELETE` | `/messages/{messageId}` | Xóa mềm trực tiếp tin nhắn vi phạm và phát realtime | Path: `messageId` |
| `PATCH` | `/rooms/{roomId}/lock` | Khóa hoặc mở khóa phòng chat trực tiếp | Body: `isLocked`, `reason` |
| `GET` | `/banned-words` | Tìm kiếm danh sách từ khóa cấm | Query: `keyword`, `page`, `size` |
| `POST` | `/banned-words` | Thêm từ khóa cấm mới (tự khôi phục nếu từng xóa mềm) | Body: `keyword`, `category`, `autoBlock` |
| `DELETE` | `/banned-words/{wordId}` | Xóa mềm từ khóa cấm | Path: `wordId` |

## Lưu ý
- Khi chọn hành động `WARN_USER` và số cảnh báo `CONFIRMED` đạt ngưỡng cấu hình (`app.moderation.auto-lock-warning-threshold`), hệ thống tự động khóa tài khoản và ngắt kết nối phiên hiện tại.
