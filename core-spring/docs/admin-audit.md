# AdminAuditLogController (`/api/v1/admin/audit-logs`)

Tra cứu nhật ký thao tác kiểm toán của quản trị viên (`ADMIN` / `DEV`). Yêu cầu vai trò `ADMIN` hoặc `DEV`.

## Endpoints

| Method | Endpoint | Mô tả | Dữ liệu chính |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Lấy danh sách nhật ký thao tác theo bộ lọc | Query: `actorId`, `action` (`AuditActionEnum`), `targetType`, `keyword`, `fromDate`, `toDate`, `page`, `size` |
