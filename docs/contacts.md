# ContactController

Base path: `/api/v1/contacts`

Controller này quản lý danh bạ của người dùng hiện tại: xem, tìm kiếm, thay đổi trạng thái và khôi phục liên hệ.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| `POST` | `/` | Thêm người dùng vào danh bạ. |
| `GET` | `/?page=0&size=20` | Lấy danh bạ có phân trang. |
| `GET` | `/friends` | Lấy danh sách bạn bè. |
| `GET` | `/friends/favorites` | Lấy bạn bè yêu thích. |
| `GET` | `/blocked` | Lấy danh sách đã chặn. |
| `GET` | `/search?keyword=...&page=0&size=20` | Tìm trong danh bạ. |
| `GET` | `/{targetUserId}` | Xem chi tiết một liên hệ. |
| `PATCH` | `/block` | Chặn hoặc bỏ chặn người dùng. |
| `PATCH` | `/friend` | Bật hoặc hủy trạng thái bạn bè. |
| `PATCH` | `/favorite` | Thêm hoặc bỏ liên hệ khỏi mục yêu thích. |
| `DELETE` | `/{targetUserId}` | Xóa mềm liên hệ khỏi danh bạ. |
| `PATCH` | `/{targetUserId}/restore` | Khôi phục liên hệ đã xóa mềm. |

Các endpoint cần access token. Những thao tác cập nhật trạng thái nhận JSON theo request tương ứng.
