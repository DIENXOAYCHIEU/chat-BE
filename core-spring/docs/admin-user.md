# AdminUserController (`/api/v1/admin/users`)

Quản lý tài khoản người dùng: lọc danh sách, xem chi tiết, khóa/mở khóa, phân quyền, buộc đăng xuất và xóa mềm/khôi phục. Yêu cầu vai trò `ADMIN` hoặc `DEV` (riêng phân quyền chỉ `DEV`).

## Endpoints

| Method | Endpoint | Quyền | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/` | `ADMIN`/`DEV` | Lọc & tìm kiếm danh sách người dùng | Query: `keyword`, `role`, `isVerified`, `isLocked`, `isDeleted`, `page`, `size`, `sortBy`, `direction` |
| `GET` | `/{userId}` | `ADMIN`/`DEV` | Xem hồ sơ chi tiết và thống kê hoạt động | Path: `userId` |
| `PATCH` | `/{userId}/status` | `ADMIN`/`DEV` | Khóa (tạm thời/vĩnh viễn) hoặc mở khóa tài khoản | Body: `isLocked`, `lockReason`, `lockedUntil` |
| `PATCH` | `/{userId}/role` | `DEV` | Thay đổi vai trò hệ thống (`USER`/`ADMIN`/`DEV`) | Body: `role` |
| `POST` | `/{userId}/force-logout` | `ADMIN`/`DEV` | Thu hồi token và ép ngắt kết nối người dùng qua Redis | Path: `userId` |
| `DELETE` | `/{userId}` | `ADMIN`/`DEV` | Xóa mềm tài khoản và thu hồi phiên đăng nhập | Path: `userId` |
| `PATCH` | `/{userId}/restore` | `ADMIN`/`DEV` | Khôi phục tài khoản đã xóa mềm | Path: `userId` |
