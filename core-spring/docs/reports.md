# ReportController (`/api/v1/reports`)

Tiếp nhận báo cáo vi phạm từ người dùng để đưa vào hàng đợi kiểm duyệt của quản trị viên. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `POST` | `/` | Gửi báo cáo vi phạm cho tin nhắn, người dùng hoặc phòng chat | Body: `targetType` (`MESSAGE`/`USER`/`ROOM`), `targetId`, `category` (`ViolationCategoryEnum`), `reason` |
