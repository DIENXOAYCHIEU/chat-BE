# Cấu trúc thư mục dự án (`backend/core-spring`) — Modular Monolith + Clean Architecture

> Kiến trúc chia 3 tầng rõ ràng:
> - **`common/`**: Thành phần dùng chung thuần kỹ thuật (`constants/`, `exception/`, `usecase/` không tiền tố `I`, `web/`).
> - **`infrastructure/`**: Hạ tầng kỹ thuật toàn cục (`config/` kèm `GroupedOpenApi` tách `user` & `admin`, `mail/`, `properties/`, `realtime/`, `security/`, `storage/` lưu file ngoài source code qua biến môi trường).
> - **`modules/`**: 8 module nghiệp vụ độc lập theo Vertical Slice (`auth`, `user`, `room`, `message`, `notification`, `moderation`, `audit`, `analytics`), chuẩn hóa cấu trúc `api/{admin,user,dto,mapper}`, `application/{port/}`, `domain/{model,enums,repository}`, `event/`, `listener/`, `infrastructure/`. Giao tiếp xuyên module qua Spring Events (`@TransactionalEventListener(AFTER_COMMIT)`) và Port interfaces, được kiểm soát tự động bằng **ArchUnit** (`ModuleArchitectureTest`).
>
> Mỗi thư mục hiển thị tối đa **2 file mẫu tiêu biểu** làm minh họa (`...` biểu thị còn các file khác; bỏ qua `target/`).

```text
core-spring/
├── .mvn/wrapper/
│   └── maven-wrapper.properties
├── Dockerfile
├── pom.xml                                      # Tích hợp Flyway, ArchUnit, SpringDoc GroupedOpenApi
└── src/
    ├── test/java/com/dienxoaychieu/chat/
    │   ├── ChatApplicationTests.java
    │   ├── ModuleArchitectureTest.java          # ArchUnit kiểm soát ranh giới Modular Monolith
    │   └── OpenApiContractExportTest.java       # Xuất contracts/rest/openapi-user.json & openapi-admin.json
    └── main/
        ├── resources/
        │   ├── db/migration/                    # Flyway SQL Migration
        │   │   ├── V1__init_schema.sql
        │   │   └── V2__add_idempotency_constraints.sql
        │   ├── application.properties
        │   └── example.application.properties   # ddl-auto=validate, app.storage.local-dir ngoài project
        └── java/com/dienxoaychieu/chat/
            ├── ChatApplication.java
            │
            ├── common/                          # [TẦNG 1: DÙNG CHUNG THUẦN KỸ THUẬT]
            │   ├── constants/
            │   │   └── AppConstants.java
            │   ├── exception/
            │   │   ├── BaseException.java
            │   │   ├── BadRequestException.java
            │   │   └── ...
            │   ├── usecase/                     # Interface UseCase chuẩn Java (bỏ tiền tố I)
            │   │   ├── CreateUseCase.java
            │   │   ├── UpdateUseCase.java
            │   │   └── ...
            │   └── web/
            │       ├── GlobalExceptionHandler.java
            │       ├── SuccessResponse.java
            │       └── ...
            │
            ├── infrastructure/                  # [TẦNG 2: HẠ TẦNG KỸ THUẬT TOÀN CỤC]
            │   ├── config/
            │   │   ├── OpenApiConfig.java       # GroupedOpenApi (user & admin) + ErrorResponse + nullable 3.1
            │   │   ├── WebConfig.java           # Phục vụ static resource từ APP_STORAGE_LOCAL_DIR
            │   │   └── ...
            │   ├── mail/
            │   │   └── MailService.java
            │   ├── properties/
            │   │   ├── AppProperties.java
            │   │   └── JwtProperties.java
            │   ├── realtime/                    # Cầu nối giao tiếp Redis với realtime-go
            │   │   ├── broker/
            │   │   │   ├── RedisInboundConsumer.java
            │   │   │   ├── RedisOutboundPublisher.java
            │   │   │   └── ...
            │   │   ├── events/
            │   │   │   ├── ControlRealtimeEvents.java
            │   │   │   ├── ForceDisconnectPayload.java
            │   │   │   └── ...
            │   │   └── transport/
            │   │       ├── RealtimeEventPublisher.java
            │   │       ├── RealtimeOutboundTransport.java
            │   │       └── ...
            │   ├── security/
            │   │   ├── SecurityConfig.java
            │   │   ├── TokenRevocationPort.java # Port thu hồi & kiểm tra blacklist token (DIP)
            │   │   └── ...
            │   └── storage/
            │       ├── FileStoragePort.java     # Port lưu trữ tệp (dễ đổi Local -> S3/MinIO)
            │       ├── LocalFileStorageService.java
            │       └── ...
            │
            └── modules/                         # [TẦNG 3: CÁC MODULE NGHIỆP VỤ ĐỘC LẬP]
                ├── auth/                        # 1. Xác thực, Mật khẩu & Quản lý phiên
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminForceLogoutController.java
                │   │   ├── dto/
                │   │   │   ├── AuthResult.java
                │   │   │   ├── LoginRequest.java
                │   │   │   └── ...
                │   │   ├── mapper/
                │   │   │   └── AuthMapper.java
                │   │   └── user/
                │   │       ├── AuthController.java
                │   │       └── AuthPasswordController.java
                │   ├── application/
                │   │   ├── AuthService.java
                │   │   ├── UserSessionControlService.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── enums/
                │   │   │   └── VerificationTypeEnum.java
                │   │   ├── model/
                │   │   │   └── VerificationToken.java
                │   │   └── repository/
                │   │       └── VerificationTokenRepository.java
                │   ├── infrastructure/
                │   │   └── RedisTokenRevocationAdapter.java
                │   └── listener/
                │       └── UserSessionEventListener.java  # @TransactionalEventListener(AFTER_COMMIT)
                │
                ├── user/                        # 2. Người dùng, Hồ sơ, Danh bạ & Presence
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminUserController.java
                │   │   ├── dto/
                │   │   │   ├── UserDto.java
                │   │   │   ├── ContactResponse.java
                │   │   │   └── ...
                │   │   ├── mapper/
                │   │   │   ├── UserMapper.java
                │   │   │   └── ...
                │   │   └── user/
                │   │       ├── UserController.java
                │   │       ├── ContactController.java
                │   │       └── ...
                │   ├── application/
                │   │   ├── port/
                │   │   │   ├── PresencePort.java
                │   │   │   └── PresenceSnapshot.java
                │   │   ├── UserQueryService.java
                │   │   ├── ContactCreateService.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── enums/
                │   │   │   ├── RoleEnum.java
                │   │   │   └── AppPermission.java
                │   │   ├── model/
                │   │   │   ├── User.java
                │   │   │   └── Contact.java
                │   │   └── repository/
                │   │       ├── UserRepository.java
                │   │       └── ContactRepository.java
                │   ├── event/
                │   │   └── UserLockedEvent.java
                │   └── infrastructure/
                │       ├── RedisPresenceListener.java
                │       ├── RedisPresenceService.java
                │       └── ...
                │
                ├── room/                        # 3. Phòng chat, Thành viên, Lời mời & Ghim
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminRoomController.java
                │   │   ├── dto/
                │   │   │   ├── request/
                │   │   │   └── response/
                │   │   ├── mapper/
                │   │   │   ├── RoomMapper.java
                │   │   │   └── ...
                │   │   └── user/
                │   │       ├── RoomController.java
                │   │       ├── RoomMemberController.java
                │   │       └── ...
                │   ├── application/
                │   │   ├── port/
                │   │   │   └── RoomMemberCachePort.java
                │   │   ├── RoomQueryService.java
                │   │   ├── RoomPinService.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── enums/
                │   │   │   ├── MemberRoleEnum.java
                │   │   │   ├── RoomPermission.java
                │   │   │   └── ...
                │   │   ├── model/
                │   │   │   ├── Room.java
                │   │   │   ├── RoomDetail.java
                │   │   │   └── ...
                │   │   └── repository/
                │   │       ├── RoomRepository.java
                │   │       ├── RoomDetailRepository.java
                │   │       └── ...
                │   ├── event/
                │   │   └── RoomMembersChangedEvent.java
                │   ├── infrastructure/
                │   │   ├── RoomMemberCacheService.java    # Đồng bộ Redis (TTL + fallback load)
                │   │   ├── InboundReadReceiptHandler.java
                │   │   └── ...
                │   └── listener/
                │       └── RoomMemberCacheListener.java   # @TransactionalEventListener(AFTER_COMMIT)
                │
                ├── message/                     # 4. Tin nhắn & Lịch sử hội thoại
                │   ├── api/
                │   │   ├── dto/
                │   │   │   ├── MessageCreateRequest.java
                │   │   │   ├── MessageResponse.java
                │   │   │   └── ...
                │   │   ├── mapper/
                │   │   │   └── MessageMapper.java
                │   │   └── user/
                │   │       └── MessageController.java
                │   ├── application/
                │   │   ├── MessageCreateService.java      # Idempotency theo clientMessageId
                │   │   ├── MessageDispatchHelper.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── enums/
                │   │   │   └── MessageTypeEnum.java
                │   │   ├── model/
                │   │   │   ├── Message.java
                │   │   │   └── MessageReaction.java
                │   │   └── repository/
                │   │       ├── MessageRepository.java
                │   │       └── MessageReactionRepository.java
                │   └── infrastructure/
                │       ├── InboundMessageHandler.java     # Bắt buộc clientMessageId (UUID) từ chat:inbound
                │       ├── InboundMessagePayload.java
                │       └── ...
                │
                ├── notification/                # 5. Thông báo hệ thống & Tương tác
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminNotificationController.java
                │   │   ├── dto/
                │   │   │   ├── NotificationResponse.java
                │   │   │   ├── AdminNotificationCreateRequest.java
                │   │   │   └── ...
                │   │   ├── mapper/
                │   │   │   ├── NotificationMapper.java
                │   │   │   └── AdminNotificationMapper.java
                │   │   └── user/
                │   │       └── NotificationController.java
                │   ├── application/
                │   │   ├── NotificationQueryService.java
                │   │   ├── AdminNotificationCreateService.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── enums/
                │   │   │   ├── NotificationTypeEnum.java
                │   │   │   └── ...
                │   │   ├── model/
                │   │   │   ├── Notification.java
                │   │   │   └── NotificationRecipient.java
                │   │   └── repository/
                │   │       ├── NotificationRepository.java
                │   │       └── NotificationRecipientRepository.java
                │   └── listener/
                │       └── NotificationDomainEventListener.java
                │
                ├── moderation/                  # 6. Kiểm duyệt nội dung, Từ cấm & Báo cáo vi phạm
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminModerationController.java
                │   │   ├── dto/
                │   │   │   ├── request/
                │   │   │   └── response/
                │   │   ├── mapper/
                │   │   │   └── AdminModerationMapper.java
                │   │   └── user/
                │   │       └── ReportController.java
                │   ├── application/
                │   │   ├── port/
                │   │   │   └── AiModerationPort.java
                │   │   ├── ContentModerationService.java
                │   │   ├── ReportCreateService.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── enums/
                │   │   │   ├── ModerationStatusEnum.java
                │   │   │   └── ...
                │   │   ├── model/
                │   │   │   ├── BannedWord.java
                │   │   │   └── ModerationAlert.java
                │   │   └── repository/
                │   │       ├── BannedWordRepository.java
                │   │       └── ModerationAlertRepository.java
                │   ├── event/
                │   │   └── AdminWarningNotificationEvent.java
                │   └── infrastructure/              # Giao tiếp với AI Moderation Worker (idempotent)
                │       ├── RedisModerationProducer.java
                │       ├── RedisModerationResultConsumer.java
                │       └── ...
                │
                ├── audit/                       # 7. Nhật ký quản trị (Audit Log)
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminAuditLogController.java
                │   │   ├── dto/
                │   │   │   └── AdminAuditLogResponse.java
                │   │   └── mapper/
                │   │       └── AdminAuditLogMapper.java
                │   ├── application/
                │   │   └── AdminAuditLogService.java
                │   ├── domain/
                │   │   ├── enums/
                │   │   │   └── AuditActionEnum.java
                │   │   ├── model/
                │   │   │   └── AdminAuditLog.java
                │   │   └── repository/
                │   │       └── AdminAuditLogRepository.java
                │   ├── event/
                │   │   └── AuditLogEvent.java
                │   └── listener/
                │       └── AuditLogEventListener.java
                │
                └── analytics/                   # 8. Thống kê tổng quan Dashboard (chỉ đọc)
                    ├── api/
                    │   ├── admin/
                    │   │   └── AdminDashboardController.java
                    │   └── dto/
                    │       ├── DashboardOverviewResponse.java
                    │       ├── GrowthStatResponse.java
                    │       └── StorageStatResponse.java
                    └── application/
                        └── DashboardQueryService.java
```
