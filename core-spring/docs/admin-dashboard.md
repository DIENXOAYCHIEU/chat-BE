# AdminDashboardController (`/api/v1/admin/dashboard`)
> **Quyền hạn:** `ADMIN`, `DEV`

## 1. Thống kê tổng quan hệ thống
- **Endpoint:** `GET /api/v1/admin/dashboard/overview`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy thống kê tổng quan thành công",
  "data": {
    "totalUsers": 1250,
    "activeUsersToday": 340,
    "onlineUsersNow": 85,
    "lockedUsers": 4,
    "totalRooms": 410,
    "totalGroupRooms": 120,
    "totalMessages": 58900,
    "messagesToday": 1420,
    "pendingModerationAlerts": 7
  }
}
```

## 2. Thống kê tăng trưởng theo ngày
- **Endpoint:** `GET /api/v1/admin/dashboard/growth?fromDate=2026-11-25&toDate=2026-12-01&groupBy=DAY`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy dữ liệu tăng trưởng thành công",
  "data": [
    { "date": "2026-12-01", "newUsers": 15, "newMessages": 1420, "newRooms": 8 }
  ]
}
```

## 3. Thống kê dung lượng lưu trữ
- **Endpoint:** `GET /api/v1/admin/dashboard/storage`
- **Response (`200 OK`):**
```json
{
  "status": 200,
  "message": "Lấy thống kê lưu trữ thành công",
  "data": {
    "totalFiles": 520,
    "totalSizeBytes": 104857600,
    "imageCount": 400,
    "imageSizeBytes": 52428800,
    "videoCount": 20,
    "videoSizeBytes": 41943040,
    "documentCount": 100,
    "documentSizeBytes": 10485760
  }
}
```