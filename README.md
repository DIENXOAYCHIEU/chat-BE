# Cấu hình Dự án (Environment Configuration)

Dự án sử dụng **Biến môi trường (Environment Variables)** để quản lý thông tin nhạy cảm và chuyển đổi linh hoạt giữa môi trường phát triển (`local`) và môi trường triển khai (`prod`).

## 1. Danh sách Biến môi trường

Trước khi chạy ứng dụng, bạn cần thiết lập các biến môi trường sau (qua file `.env`, cấu hình IDE hoặc trực tiếp trên nền tảng Deploy):

| Biến môi trường | Bắt buộc | Giá trị mặc định | Mô tả |
| :--- | :---: | :--- | :--- |
| `DB` | **Có** | *Không có* | Tên cơ sở dữ liệu MySQL (VD: `chat_db`). |
| `DB_USERNAME` | **Có** | *Không có* | Tên đăng nhập vào MySQL (VD: `root`). |
| `DB_PASSWORD` | **Có** | *Không có* | Mật khẩu đăng nhập vào MySQL. |
| `JWT_SECRET` | Không | `SECRET_KEY_123456789` | Chuỗi bí mật dùng để ký và xác thực JWT. **Bắt buộc đổi** thành chuỗi ngẫu nhiên mạnh (tối thiểu 256-bit) khi lên `prod`. |
| `JWT_EXPIRATION` | Không | `15m` | Thời gian hết hạn của Access Token (VD: `15m`, `1h`). |
| `JWT_REFRESH_EXPIRATION` | Không | `7d` | Thời gian hết hạn của Refresh Token (VD: `7d`, `30d`). |
| `APP_ENV` | Không | `local` | Môi trường chạy ứng dụng (`local` hoặc `prod`). |

---

## 2. Hướng dẫn thiết lập theo môi trường

### Chạy ở máy cá nhân (Local)

1. Tạo cơ sở dữ liệu trống trong MySQL (ví dụ: `CREATE DATABASE chat_db;`).
2. Thiết lập biến môi trường trong IDE (IntelliJ IDEA / Eclipse / VS Code) hoặc tạo file `.env` ở thư mục gốc của dự án:
   ```env
   DB=chat_db
   DB_USERNAME=root
   DB_PASSWORD=mat_khau_cua_ban
   
   # Tùy chọn (có thể bỏ qua để dùng giá trị mặc định)
   JWT_SECRET=chuoi_bi_mat_local_cua_ban
   APP_ENV=local
   ```
3. Khởi chạy ứng dụng. Server sẽ mặc định chạy tại cổng `8080` (`http://localhost:8080`).

### Khi triển khai lên Server (Deploy / Production)

Trên các nền tảng Cloud (Render, Railway, Docker, VPS...), hãy thêm các biến môi trường sau vào mục **Environment Variables**:

```env
DB=ten_db_tren_server
DB_USERNAME=user_db_tren_server
DB_PASSWORD=password_db_tren_server
JWT_SECRET=chuoi_bi_mat_sieu_manh_va_ngau_nhien_cho_production
APP_ENV=prod
```