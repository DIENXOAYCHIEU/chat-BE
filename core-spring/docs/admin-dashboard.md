# AdminDashboardController (`/api/v1/admin/dashboard`)

Thống kê tổng quan hệ thống, tăng trưởng theo ngày và dung lượng lưu trữ tệp. Yêu cầu vai trò `ADMIN` hoặc `DEV`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/overview` | Lấy chỉ số tổng quan (users, online, locked, rooms, messages, pending alerts) | — |
| `GET` | `/growth` | Thống kê người dùng, tin nhắn và phòng mới theo từng ngày | Query: `fromDate`, `toDate`, `groupBy` |
| `GET` | `/storage` | Thống kê số lượng và tổng dung lượng lưu trữ theo từng loại tệp (`IMAGE`, `VIDEO`, `AUDIO`, `FILE`) | — |
