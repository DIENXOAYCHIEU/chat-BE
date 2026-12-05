# ContactController (`/api/v1/contacts`)

Quản lý danh bạ, danh sách bạn bè, yêu thích, chặn người dùng và xóa mềm/khôi phục liên hệ. Yêu cầu `Bearer Token`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `POST` | `/` | Thêm người dùng vào danh bạ | Body: `email`, `nickname` (hoặc thông tin liên hệ) |
| `GET` | `/` | Lấy toàn bộ danh bạ (phân trang, mặc định sắp xếp A-Z) | Query: `page`, `size`, `sort` |
| `GET` | `/friends` | Lấy danh sách bạn bè chính thức (`isFriend = true`) | Query: `page`, `size`, `sort` |
| `GET` | `/friends/favorites` | Lấy danh sách bạn bè yêu thích (`isFavorite = true`) | Query: `page`, `size`, `sort` |
| `GET` | `/blocked` | Lấy danh sách liên hệ đang bị chặn (`isBlocked = true`) | Query: `page`, `size`, `sort` |
| `GET` | `/search` | Tìm kiếm liên hệ theo tên, username hoặc email | Query: `keyword`, `page`, `size`, `sort` |
| `GET` | `/{targetUserId}` | Xem chi tiết một liên hệ | Path: `targetUserId` |
| `PATCH` | `/block` | Chặn hoặc bỏ chặn người dùng | Body: `targetUserId`, `isBlocked` |
| `PATCH` | `/favorite` | Ghim hoặc bỏ ghim bạn bè yêu thích | Body: `targetUserId`, `isFavorite` |
| `DELETE` | `/{targetUserId}` | Xóa mềm một liên hệ khỏi danh bạ | Path: `targetUserId` |
| `PATCH` | `/{targetUserId}/restore` | Khôi phục liên hệ đã xóa mềm | Path: `targetUserId` |
