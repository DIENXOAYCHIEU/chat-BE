# Core Spring (`core-spring`)

`core-spring` là dịch vụ backend trung tâm (REST API & Business Logic Core) của hệ thống Chat, được xây dựng trên **Spring Boot** và **Java**. Module này chịu trách nhiệm xử lý toàn bộ nghiệp vụ người dùng, xác thực/phân quyền, quản trị hệ thống, lưu trữ dữ liệu trên **MySQL**, lưu tệp tải lên cục bộ, gửi email OTP bất đồng bộ và trao đổi sự kiện thời gian thực (realtime) với **Go Realtime Gateway (`realtime-go`)** thông qua **Redis (Pub/Sub & Streams)**.

---

## 1. Công nghệ & Thành phần chính

- **Ngôn ngữ & Framework:** Java 27 (`pom.xml`, Docker build với Eclipse Temurin 25), Spring Boot `4.1.1`
- **Web & Validation:** Spring Web MVC, Bean Validation (`spring-boot-starter-validation`)
- **Cơ sở dữ liệu:** Spring Data JPA / Hibernate, MySQL (`mysql-connector-j`), JPA Auditing
- **Bảo mật & Xác thực:** Spring Security (Stateless), JWT (`io.jsonwebtoken:jjwt-*` `0.12.6`), `BCryptPasswordEncoder`, `HttpOnly` Refresh Cookie
- **Realtime Bridge:** Spring Data Redis (`RedisTemplate`, Pub/Sub & Redis Streams) kết nối tới Go Realtime Gateway
- **Email:** Spring Mail (`JavaMailSender`, gửi bất đồng bộ qua `@EnableAsync`)
- **Tài liệu API:** SpringDoc OpenAPI / Swagger UI (`springdoc-openapi-starter-webmvc-ui` `2.8.5`)
- **Tiện ích:** Lombok, ModelMapper

---

## 2. Kiến trúc & Cấu trúc mã nguồn

Mã nguồn nằm tại `src/main/java/com/dienxoaychieu/chat/`:

| Package | Vai trò |
| :--- | :--- |
| `config/` | Cấu hình ứng dụng: `AppProperties` (env, CORS, cookie, Redis channels), `JpaAuditingConfig`, `ModelMapperConfig`, `OpenApiConfig` (Bearer JWT), `RedisConfig` (tự động kết nối & retry Redis mỗi 10s, không làm sập app nếu Redis chưa bật), `WebConfig` (static resource `/uploads/**`). |
| `security/` | `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`, `UserDetailsServiceImpl`. |
| `common/` | Thành phần dùng chung: `SuccessResponse`, `ErrorResponse`, `AppConstants`, `ImageFileValidator`, `StringToNotificationTypeConverter`, các `enums` và interface CRUD/Search (`ICreate`, `IUpdate`, `IDelete`, `IRestore`, `ISearch`, `IValidate`). |
| `core/` | Lớp lõi dùng chung: JPA `entities/`, `converters/` (Enum converters), `repositories/`, `exceptions/` (`GlobalExceptionHandler`), `services/` (Base services, `LocalFileStorageService`, `MailService`, Verification OTP services), `realtime/` & `broker/` (cầu nối Redis với Go Gateway). |
| `modules/user/` | Toàn bộ REST API, DTO, Mapper, Service, Validator và Redis Inbound Event Handlers phục vụ người dùng cuối. |
| `modules/admin/` | Toàn bộ REST API, DTO, Mapper, Service và Validator phục vụ quản trị viên (`ADMIN`) và nhà phát triển (`DEV`). |

### Quy ước API chung
- **Tiền tố REST API:** `/api/v1/**`
- **Định dạng phản hồi chuẩn:**
  - Thành công: `SuccessResponse<T>` (`status`, `message`, `data`, `timestamp`)
  - Lỗi: `ErrorResponse` (`status`, `error`, `message`, `details`, `timestamp`) được chuẩn hóa qua `GlobalExceptionHandler` (`400`, `401`, `403`, `404`, `409`, `500`).
- **Tài liệu chi tiết từng API:** Xem thư mục [`docs/`](docs/README.md) hoặc truy cập Swagger UI khi chạy server tại `/swagger-ui.html` (OpenAPI JSON tại `/v3/api-docs`).

---

## 3. Toàn bộ chức năng hiện có

### A. Phân hệ Người dùng (`modules/user`)

#### 1. Xác thực & Tài khoản (`/api/v1/auth`)
- **Đăng ký & Xác thực Email OTP (`POST /register`, `/verify-email`, `/resend-verification`):**
  - Tạo tài khoản mới (mã hóa mật khẩu bằng BCrypt) và gửi mã OTP **6 chữ số** (`SecureRandom`) qua email.
  - Giới hạn chống spam gửi lại OTP (**60 giây** cooldown), OTP có thời hạn cấu hình (`app.security.reset-password.expiration-minutes`, mặc định 5 phút).
  - Kích hoạt `isVerified = true` sau khi xác thực thành công và cấp luôn Access Token + Refresh Token.
- **Đăng nhập & Phiên làm việc (`POST /login`, `/refresh`, `/logout`, `GET /me`):**
  - Đăng nhập bằng email & mật khẩu; kiểm tra trạng thái xác thực email và khóa tài khoản (tự động mở khóa nếu đã qua thời điểm `lockedUntil`).
  - Access Token trả về trong JSON body; Refresh Token lưu dưới dạng **HttpOnly Cookie** (`refreshToken`, path `/api/v1/auth`), hỗ trợ xoay vòng (rotation) khi gọi `/refresh` và thu hồi trong DB khi `/logout`.
  - Tự động bật cờ `Secure` và `SameSite=None` cho cookie khi `APP_ENV` là `prod` hoặc `ngrok` (cross-site HTTPS); mặc định `SameSite=Lax` ở `local`.
- **Quên & Thiết lập mật khẩu (`/password/forgot`, `/password/reset`, `/password/set/otp`, `/password/set`):**
  - Gửi OTP quên mật khẩu và đặt lại mật khẩu mới.
  - Hỗ trợ gửi OTP và thiết lập mật khẩu lần đầu cho tài khoản đã đăng nhập.

#### 2. Hồ sơ cá nhân & Tìm kiếm người dùng (`/api/v1/users`)
- **Tìm kiếm người dùng (`GET /search`):** Tìm theo `keyword` (tên hiển thị, username, email) có phân trang.
- **Cập nhật hồ sơ (`PUT /profile`):** Cập nhật tên hiển thị (`name`) và tiểu sử (`bio`).
- **Đổi mật khẩu (`PATCH /password`):** Yêu cầu xác nhận mật khẩu cũ và cập nhật mật khẩu mới.
- **Cập nhật ảnh đại diện & ảnh bìa (`PATCH /avatar`, `PATCH /background`):**
  - Nhận `multipart/form-data`, kiểm tra qua `ImageFileValidator` (tối đa **5MB**, chỉ chấp nhận `image/jpeg`, `image/png`, `image/webp`).
  - Lưu trữ cục bộ vào thư mục `uploads/` (chống Path Traversal) và phục vụ tĩnh qua `/uploads/**`.

#### 3. Danh bạ & Quản lý bạn bè (`/api/v1/contacts`)
- **Thêm liên hệ (`POST /api/v1/contacts`):** Thêm người dùng khác vào danh bạ theo email (tự động khôi phục và reset trạng thái nếu liên hệ đó từng bị xóa mềm trước đây).
- **Truy vấn danh bạ (`GET /`, `/friends`, `/friends/favorites`, `/blocked`, `/search`, `/{targetUserId}`):**
  - Lấy toàn bộ danh bạ, danh sách bạn bè chính thức (`isFriend = true`), bạn bè yêu thích (`isFavorite = true`), người bị chặn (`isBlocked = true`), tìm kiếm theo tên/username/email và xem chi tiết một liên hệ (hỗ trợ phân trang & sắp xếp mặc định theo tên tăng dần).
- **Quản lý trạng thái (`PATCH /block`, `PATCH /favorite`):** Chặn/bỏ chặn người dùng và ghim/bỏ ghim vào danh sách yêu thích.
- **Xóa mềm & Khôi phục (`DELETE /{targetUserId}`, `PATCH /{targetUserId}/restore`):** Xóa mềm liên hệ (`deleted_at`) và khôi phục lại khi cần.

#### 4. Phòng trò chuyện (`/api/v1/rooms`)
- **Tạo phòng (`POST /api/v1/rooms`):**
  - **Phòng 1-1 (`PRIVATE`):** Bắt buộc có đúng 1 thành viên khác; tự động trả về phòng hiện có nếu giữa hai người đã tồn tại phòng `PRIVATE`.
  - **Phòng nhóm (`GROUP`):** Bắt buộc có tên nhóm; người tạo tự động giữ vai trò `ADMIN` của nhóm.
- **Danh sách & Tìm kiếm (`GET /`, `/private`, `/group`, `/search`, `/{roomId}`):** Lấy danh sách phòng của người dùng hiện tại (tất cả hoặc lọc theo loại `PRIVATE` / `GROUP`), tìm kiếm theo từ khóa và xem chi tiết phòng.
- **Cập nhật thông tin phòng (`PATCH /name`, `/avatar`, `/background`, `/approval`):** Đổi tên, ảnh đại diện, ảnh bìa và bật/tắt chế độ yêu cầu duyệt thành viên khi tham gia qua link mời (`requireApproval`).
- **Khóa/Mở khóa nhắn tin thành viên (`PATCH /mute`):** Cho phép `ADMIN` của nhóm khóa quyền gửi tin nhắn của một thành viên (có thể đặt thời hạn `mutedUntil`); không áp dụng với chính mình hoặc `ADMIN` khác.
- **Giải tán nhóm (`DELETE /{roomId}`):** Xóa nhóm trò chuyện.
- **Kiểm soát khóa phòng (`RoomLockValidator`):** Ngăn các thao tác trong phòng nếu phòng đã bị quản trị viên hệ thống khóa (`isLocked = true`).

#### 5. Thành viên phòng (`/api/v1/rooms`)
- **Xem danh sách (`GET /{roomId}/members`, `GET /{roomId}/members/pending`):** Xem thành viên chính thức (`APPROVED`) và hàng đợi chờ duyệt (`PENDING` — dành cho `ADMIN` phòng).
- **Mời & Quản lý thành viên (`PATCH /members/add`, `/members/remove`, `/members/respond`):**
  - Gửi lời mời trực tiếp vào nhóm, phản hồi lời mời (`ACCEPTED` / `REJECTED`), xóa thành viên khỏi nhóm hoặc tự rời nhóm.
- **Duyệt & Hủy yêu cầu tham gia (`PATCH /members/approval`, `DELETE /{roomId}/members/pending`):**
  - `ADMIN` phòng duyệt (`APPROVED`) hoặc từ chối (`REJECTED`) yêu cầu trong hàng đợi; đồng bộ cache thành viên lên Redis và gửi thông báo kết quả.
  - Người dùng có thể tự hủy yêu cầu tham gia đang chờ duyệt của chính mình.
- **Phân quyền trong nhóm (`PATCH /role`):** `ADMIN` phòng nâng/hạ quyền (`ADMIN` / `MEMBER`); tự động gỡ trạng thái mute khi thăng cấp lên `ADMIN` và đảm bảo nhóm luôn còn ít nhất 1 `ADMIN`.

#### 6. Link mời tham gia nhóm (`/api/v1/rooms`)
- **Quản lý link mời (dành cho `ADMIN` phòng):**
  - `POST /{roomId}/invites`: Tạo mã mời công khai (tuỳ chọn thời hạn `expiresAt` và số lượt dùng tối đa `maxUses`).
  - `GET /{roomId}/invites`: Lấy danh sách link mời hiện có của phòng.
  - `DELETE /{roomId}/invites/{inviteId}`: Thu hồi (vô hiệu hóa) link mời.
- **Sử dụng link mời:**
  - `GET /invites/{code}`: Xem trước thông tin phòng qua mã mời.
  - `POST /invites/{code}/join`: Tham gia nhóm qua mã mời (vào thẳng nếu `requireApproval = false`, hoặc đưa vào hàng đợi `PENDING` và thông báo cho các `ADMIN` phòng nếu `requireApproval = true`).

#### 7. Tin nhắn (`/api/v1/messages`)
- **Gửi tin nhắn (`POST /api/v1/messages`):**
  - Hỗ trợ cả `application/json` (văn bản) và `multipart/form-data` (kèm tệp tải lên lưu tại `uploads/messages/`).
  - Hỗ trợ các loại tin nhắn (`MessageTypeEnum`): `TEXT`, `IMAGE`, `VIDEO`, `AUDIO`, `FILE`, `SYSTEM`.
  - Hỗ trợ trả lời tin nhắn (`replyToId` trong cùng phòng), kiểm tra quyền nhắn tin (`isChatLocked()`), tự động cập nhật `lastMessageId` của phòng, cập nhật `lastReadMessageId` cho người gửi, tạo thông báo `NEW_MESSAGE` và phát sự kiện realtime `NEW_MESSAGE`.
- **Truy vấn & Tìm kiếm (`GET /room/{roomId}`, `GET /room/{roomId}/search`):** Lấy lịch sử tin nhắn theo phòng (phân trang) và tìm kiếm tin nhắn theo từ khóa trong phòng.
- **Thu hồi tin nhắn (`DELETE /{messageId}`):**
  - Xóa mềm tin nhắn (`isDeleted = true`) và phát sự kiện realtime `MESSAGE_DELETED`.
  - Người gửi được thu hồi trong vòng **15 phút**; `ADMIN` phòng có thể xóa tin nhắn bất kỳ lúc nào.

#### 8. Thông báo & Lời mời kết bạn (`/api/v1/notifications`)
- **Quy trình kết bạn (`/friend-requests/{targetUserId}`, `/friend-requests/respond`, `/friend-requests/sent-ids`):**
  - Gửi lời mời kết bạn, thu hồi lời mời đã gửi, lấy danh sách ID người nhận đang chờ phản hồi, và phản hồi (`ACCEPTED` / `REJECTED` — khi chấp nhận sẽ thiết lập quan hệ bạn bè trong `contacts` và cập nhật thông báo).
- **Quản lý thông báo (`GET /`, `/unread-count`, `PATCH /{notificationId}/read`, `PATCH /read-all`, `DELETE /{notificationId}`):**
  - Lấy danh sách thông báo của người dùng hiện tại (tất cả hoặc lọc theo `NotificationTypeEnum`: `FRIEND_REQUEST`, `FRIEND_ACCEPTED`, `GROUP_INVITE`, `NEW_MESSAGE`, `MENTION`, `ADMIN_ANNOUNCEMENT`, `SYSTEM`).
  - Đếm số thông báo chưa đọc, đánh dấu đã đọc 1 thông báo / toàn bộ thông báo (có đồng bộ realtime), và xóa thông báo cá nhân.

#### 9. Cầu nối Realtime qua Redis (kết hợp `realtime-go`)
- **Inbound Events (nhận từ Redis Stream `chat:inbound`, consumer group `spring-chat-group`):**
  - `MESSAGE`: Lưu và phát tin nhắn mới vào phòng, đồng bộ cache thành viên phòng lên Redis.
  - `TYPING_START` / `TYPING_STOP`: Kiểm tra thành viên thuộc phòng và phát trạng thái đang nhập (`TypingEventPayload`).
  - `READ_RECEIPT`: Cập nhật `lastReadMessageId` của thành viên trong phòng.
  - `PING`: Gia hạn trạng thái online (`presence:online`, `presence:last_seen:<username>`).
- **Outbound Events (đẩy ra Redis Pub/Sub `chat:outbound` sau khi commit transaction DB):**
  - Gửi tới đích riêng của user (`/queue/notifications`), phòng chat (`/topic/rooms.{roomId}`), toàn cục (`/topic/notifications.global`), hoặc trạng thái hiện diện (`/topic/presence`).
  - Các sự kiện hỗ trợ (`RealtimeEvents`): `NEW_MESSAGE`, `MESSAGE_DELETED`, `TYPING_START`, `TYPING_STOP`, `NEW_NOTIFICATION`, `NOTIFICATION_UPDATED`, `NOTIFICATION_READ`, `NOTIFICATION_DELETED`, `NOTIFICATIONS_READ_ALL`, `ROOM_MESSAGE_NOTIFICATIONS_READ`, `USER_ONLINE`, `USER_OFFLINE`.
- **Presence & Cache (`RedisPresenceService`, lắng nghe `chat:presence`):**
  - Cập nhật online/offline trên Redis, ghi `lastActiveAt` vào MySQL khi user offline và warm-up danh sách thành viên các phòng (`room:members:<roomId>`) lên Redis khi ứng dụng khởi động.

---

### B. Phân hệ Quản trị (`modules/admin`)

> Tất cả API dưới `/api/v1/admin/**` yêu cầu tài khoản có vai trò `ADMIN` hoặc `DEV` (riêng cập nhật vai trò người dùng yêu cầu `DEV`).

#### 1. Thống kê Dashboard (`/api/v1/admin/dashboard`)
- **Tổng quan (`GET /overview`):** Tổng số người dùng, số người dùng hoạt động hôm nay, số người dùng online (trong 5 phút gần nhất), số tài khoản bị khóa, tổng số phòng, số phòng nhóm, tổng tin nhắn, tin nhắn hôm nay và số cảnh báo kiểm duyệt đang `PENDING`.
- **Tăng trưởng (`GET /growth`):** Thống kê số người dùng mới, tin nhắn mới và phòng mới theo từng ngày trong khoảng `[fromDate, toDate]`.
- **Lưu trữ (`GET /storage`):** Endpoint thống kê dung lượng tệp đính kèm/media (hiện đang trả về cấu trúc khung giá trị `0`, sẵn sàng cho phần đo dung lượng lưu trữ thực tế).

#### 2. Quản lý Người dùng (`/api/v1/admin/users`)
- **Danh sách & Chi tiết (`GET /`, `GET /{userId}`):** Lọc người dùng theo `keyword`, `role`, `isVerified`, `isLocked`, `isDeleted` (kèm phân trang, sắp xếp động) và xem hồ sơ chi tiết cùng lịch sử hoạt động.
- **Khóa / Mở khóa tài khoản (`PATCH /{userId}/status`):** Khóa tạm thời (kèm `lockedUntil`, `lockReason`) hoặc vĩnh viễn; tự động thu hồi Refresh Token khi khóa.
- **Phân quyền hệ thống (`PATCH /{userId}/role` — chỉ `DEV`):** Thay đổi vai trò giữa `USER`, `ADMIN`, `DEV`.
- **Cưỡng chế đăng xuất (`POST /{userId}/force-logout`):** Thu hồi toàn bộ phiên/Refresh Token của người dùng.
- **Xóa mềm & Khôi phục (`DELETE /{userId}`, `PATCH /{userId}/restore`):** Xóa mềm tài khoản và khôi phục lại tài khoản đã xóa.

#### 3. Kiểm duyệt nội dung & Từ khóa cấm (`/api/v1/admin/moderation`)
- **Cảnh báo vi phạm (`GET /alerts`, `GET /alerts/{alertId}`, `PATCH /alerts/{alertId}/resolve`):**
  - Lọc danh sách cảnh báo theo trạng thái (`PENDING`, `CONFIRMED`, `DISMISSED`), loại đối tượng (`ModerationTargetTypeEnum`) và danh mục vi phạm (`SPAM`, `HATE_SPEECH`, `NSFW`, `VIOLENCE`, `SCAM`, `BANNED_KEYWORD`, `OTHER`).
  - Xem chi tiết cảnh báo kèm ngữ cảnh tin nhắn xung quanh và điểm tin cậy AI (`aiConfidenceScore`, `aiSummary`).
  - Xử lý cảnh báo (`CONFIRMED` / `DISMISSED`) kèm hành động thực thi (`NONE`, `WARN_USER`, `DELETE_MESSAGE`, `LOCK_USER`, `LOCK_ROOM`).
- **Can thiệp trực tiếp (`DELETE /messages/{messageId}`, `PATCH /rooms/{roomId}/lock`):** Gỡ tin nhắn vi phạm và khóa/mở khóa phòng chat vi phạm (kèm lý do).
- **Quản lý từ khóa cấm (`GET /banned-words`, `POST /banned-words`, `DELETE /banned-words/{wordId}`):** Thêm/xem/xóa mềm từ khóa cấm theo danh mục vi phạm với cờ `autoBlock` (tự động khôi phục nếu thêm lại từ khóa từng xóa mềm).

#### 4. Thông báo hệ thống (`/api/v1/admin/notifications`)
- **Phát thông báo (`POST /`):** Gửi thông báo hệ thống tới danh sách người dùng chỉ định (`SPECIFIC`) hoặc toàn bộ hệ thống (`ALL`) và đẩy realtime qua Redis.
- **Lịch sử phát hành (`GET /`):** Tìm kiếm và xem danh sách các đợt thông báo đã gửi kèm thống kê tỷ lệ đã đọc.
- **Thu hồi thông báo (`DELETE /{broadcastId}`):** Xóa/thu hồi hàng loạt thông báo đã gửi nhầm và phát sự kiện realtime `NOTIFICATION_DELETED` tới client.

---

## 4. Biến môi trường & Cấu hình

Các biến môi trường được ánh xạ trong [`example.application.properties`](src/main/resources/example.application.properties):

| Biến môi trường | Giá trị mặc định | Mô tả |
| :--- | :--- | :--- |
| `BACKEND_PORT` | `8080` | Cổng HTTP của dịch vụ Spring Boot. |
| `DB_HOST` | `localhost` | Host của MySQL (`mysql` khi chạy Docker Compose). |
| `DB_PORT` | `3306` | Cổng kết nối MySQL. |
| `DB_NAME` / `DB` | `chat_db` | Tên cơ sở dữ liệu MySQL. |
| `DB_USERNAME` | `root` | Tên đăng nhập MySQL. |
| `DB_PASSWORD` | `123456` | Mật khẩu đăng nhập MySQL. |
| `REDIS_HOST` | `localhost` | Host của Redis (`redis` khi chạy Docker Compose). |
| `REDIS_PORT` | `6379` | Cổng kết nối Redis. |
| `REDIS_PASSWORD` | *(rỗng)* | Mật khẩu Redis (nếu có). |
| `REDIS_CHANNEL_OUTBOUND` | `chat:outbound` | Kênh Redis Pub/Sub đẩy sự kiện ra Go Gateway. |
| `REDIS_STREAM_INBOUND` | `chat:inbound` | Tên Redis Stream nhận sự kiện từ Go Gateway. |
| `REDIS_STREAM_GROUP` | `spring-chat-group` | Tên Consumer Group đọc Redis Stream. |
| `REDIS_CHANNEL_PRESENCE` | `chat:presence` | Kênh Redis Pub/Sub nhận cập nhật online/offline. |
| `JWT_SECRET` | *(khóa mẫu >= 256-bit)* | Chuỗi bí mật ký JWT (cần đồng bộ với `realtime-go` và đổi khi lên `prod`). |
| `JWT_EXPIRATION` | `15m` | Thời gian hết hạn Access Token. |
| `JWT_REFRESH_EXPIRATION` | `7d` | Thời gian hết hạn Refresh Token. |
| `APP_ENV` | `local` | Môi trường chạy (`local`, `ngrok` hoặc `prod`). |
| `APP_ALLOWED_ORIGINS` | `http://localhost:5173,...` | Danh sách origin được phép CORS (phân cách bằng dấu phẩy). |
| `MAIL_HOST` | `smtp.gmail.com` | Máy chủ SMTP gửi email OTP. |
| `MAIL_PORT` | `587` | Cổng SMTP. |
| `MAIL_USERNAME` | *(rỗng)* | Tài khoản email gửi OTP. |
| `MAIL_PASSWORD` | *(rỗng)* | App Password của tài khoản SMTP. |
| `RESET_PASSWORD_EXPIRATION` | `5` | Thời hạn hiệu lực của mã OTP (tính bằng phút). |
| `app.upload.dir` | `uploads` | Thư mục lưu trữ tệp tải lên cục bộ. |

---

## 5. Hướng dẫn khởi chạy nhanh

### Chạy cục bộ (Local)
1. Khởi tạo database trống trong MySQL (ví dụ: `CREATE DATABASE chat_db;`). Đảm bảo Redis đang chạy nếu muốn dùng tính năng realtime (nếu Redis tắt, ứng dụng vẫn chạy bình thường ở chế độ REST API và tự thử kết nối lại mỗi 10 giây).
2. Sao chép `src/main/resources/example.application.properties` thành `src/main/resources/application.properties` và cập nhật thông tin kết nối phù hợp (hoặc truyền qua biến môi trường).
3. Chạy ứng dụng bằng Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
   Hoặc trên Windows:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Sau khi khởi động (mặc định cổng `8080`), mở Swagger UI tại: `http://localhost:8080/swagger-ui.html`.

### Build & chạy bằng Docker
`core-spring` đã cung cấp [`Dockerfile`](Dockerfile) multi-stage (build JAR với Maven + Temurin 25, runtime JRE Alpine, tạo sẵn `/app/uploads` và expose cổng `8080`). Có thể build trực tiếp hoặc chạy chung trong stack Docker Compose của thư mục `backend/`.
