# Cấu trúc thư mục dự án (`backend/core-spring`) — Modular Monolith + Clean Architecture

> Kiến trúc chia 2 tầng: **`shared/`** (hạ tầng & dùng chung thuần kỹ thuật với các DIP ports `FileStoragePort`, `TokenRevocationPort`, `InboundUserResolverPort`, `PresenceHeartbeatPort`, RBAC capabilities `AppPermission` sẵn sàng mở rộng vai trò mới như `CREATOR`) và **`modules/`** (7 module nghiệp vụ độc lập theo Vertical Slice: `auth`, `user`, `room`, `message`, `notification`, `moderation`, `audit`, giao tiếp bất đồng bộ qua Spring Events).
> Mỗi thư mục hiển thị tối đa **2 file mẫu tiêu biểu** làm minh họa (`...` biểu thị còn các file khác; bỏ qua `target/`).

```text
core-spring/
├── .mvn/wrapper/
│   └── maven-wrapper.properties
├── uploads/
│   ├── avatars/
│   ├── backgrounds/
│   ├── room-avatars/
│   └── room-backgrounds/
├── Dockerfile
├── pom.xml
└── src/
    ├── test/java/com/dienxoaychieu/chat/
    │   ├── ChatApplicationTests.java
    │   └── OpenApiContractExportTest.java       # Xuất contracts/rest/openapi.json
    └── main/
        ├── resources/
        │   ├── application.properties
        │   └── example.application.properties
        └── java/com/dienxoaychieu/chat/
            ├── ChatApplication.java
            │
            ├── shared/                          # [TẦNG 1: HẠ TẦNG & DÙNG CHUNG THUẦN KỸ THUẬT]
            │   ├── config/
            │   │   ├── JpaAuditingConfig.java
            │   │   ├── OpenApiConfig.java       # Kèm Customizer xuất ErrorCode & nullable 3.1 vào OpenAPI
            │   │   └── ...
            │   ├── enums/
            │   │   └── RoleEnum.java            # Map với AppPermission (sẵn sàng mở rộng role mới)
            │   ├── events/                      # Spring Domain Events (gỡ vòng phụ thuộc giữa các module)
            │   │   ├── AuditLogEvent.java
            │   │   ├── UserLockedEvent.java
            │   │   └── ...
            │   ├── exceptions/
            │   │   ├── BaseException.java
            │   │   ├── BadRequestException.java
            │   │   └── ...
            │   ├── mail/
            │   │   ├── MailService.java
            │   │   └── VerificationTypeEnum.java
            │   ├── properties/
            │   │   ├── AppProperties.java
            │   │   └── JwtProperties.java
            │   ├── realtime/                    # Cầu nối giao tiếp với realtime-go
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
            │   │   ├── AppPermission.java       # Quyền hạn mức hệ thống (OCP)
            │   │   ├── TokenRevocationPort.java # Port kiểm tra blacklist token (DIP)
            │   │   └── ...
            │   ├── storage/
            │   │   ├── FileStoragePort.java     # Interface (dễ đổi Local -> S3/MinIO)
            │   │   ├── LocalFileStorageService.java
            │   │   └── ...
            │   └── web/
            │       ├── interfaces/
            │       │   ├── ICreate.java
            │       │   ├── IUpdate.java
            │       │   └── ...
            │       ├── GlobalExceptionHandler.java
            │       ├── SuccessResponse.java
            │       └── ...
            │
            └── modules/                         # [TẦNG 2: CÁC MODULE NGHIỆP VỤ ĐỘC LẬP]
                ├── auth/                        # 1. Xác thực, Mật khẩu & Quản lý phiên
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminForceLogoutController.java
                │   │   ├── dto/
                │   │   │   ├── AuthResult.java
                │   │   │   ├── LoginRequest.java
                │   │   │   └── ...
                │   │   ├── user/
                │   │   │   ├── AuthController.java
                │   │   │   └── AuthPasswordController.java
                │   │   └── AuthMapper.java
                │   ├── application/
                │   │   ├── AuthService.java
                │   │   ├── UserSessionControlService.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── VerificationToken.java
                │   │   └── VerificationTokenRepository.java
                │   └── event/
                │       └── UserSessionEventListener.java  # Lắng nghe UserLockedEvent -> thu hồi token
                │
                ├── user/                        # 2. Người dùng, Hồ sơ, Danh bạ & Presence
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminUserController.java
                │   │   ├── dto/
                │   │   │   ├── UserDto.java
                │   │   │   ├── ContactResponse.java
                │   │   │   └── ...
                │   │   ├── user/
                │   │   │   ├── UserController.java
                │   │   │   ├── ContactController.java
                │   │   │   └── ...
                │   │   ├── UserMapper.java
                │   │   └── ...
                │   ├── application/
                │   │   ├── BaseUserService.java
                │   │   ├── ContactCreateService.java
                │   │   └── ...
                │   ├── broker/
                │   │   ├── RedisPresenceListener.java
                │   │   ├── RedisPresenceService.java
                │   │   └── ...
                │   └── domain/
                │       ├── User.java
                │       ├── Contact.java
                │       └── ...
                │
                ├── room/                        # 3. Phòng chat, Thành viên, Lời mời & Ghim
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminRoomController.java
                │   │   ├── dto/
                │   │   │   ├── RoomResponse.java
                │   │   │   ├── AdminRoomDetailResponse.java
                │   │   │   └── ...
                │   │   ├── user/
                │   │   │   ├── RoomController.java
                │   │   │   ├── RoomMemberController.java
                │   │   │   └── ...
                │   │   ├── RoomMapper.java
                │   │   └── ...
                │   ├── application/
                │   │   ├── BaseRoomService.java
                │   │   ├── RoomPinService.java
                │   │   └── ...
                │   ├── broker/
                │   │   ├── RoomMemberCacheService.java    # Đồng bộ room:members:* cho Go
                │   │   ├── InboundReadReceiptHandler.java
                │   │   └── ...
                │   └── domain/
                │       ├── Room.java
                │       ├── MemberRoleEnum.java            # Gắn RoomPermission + hierarchyLevel (sẵn sàng Creator)
                │       └── ...
                │
                ├── message/                     # 4. Tin nhắn & Lịch sử hội thoại
                │   ├── api/
                │   │   ├── dto/
                │   │   │   ├── MessageCreateRequest.java
                │   │   │   ├── MessageResponse.java
                │   │   │   └── ...
                │   │   ├── user/
                │   │   │   └── MessageController.java
                │   │   └── MessageMapper.java
                │   ├── application/
                │   │   ├── MessageCreateService.java
                │   │   ├── MessageDispatchHelper.java
                │   │   └── ...
                │   ├── broker/
                │   │   ├── InboundMessageHandler.java     # Nhận từ Redis Stream chat:inbound
                │   │   ├── InboundMessagePayload.java
                │   │   └── ...
                │   └── domain/
                │       ├── Message.java
                │       ├── MessageRepository.java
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
                │   │   ├── user/
                │   │   │   └── NotificationController.java
                │   │   ├── NotificationMapper.java
                │   │   └── AdminNotificationMapper.java
                │   ├── application/
                │   │   ├── NotificationQueryService.java
                │   │   ├── AdminNotificationCreateService.java
                │   │   └── ...
                │   ├── domain/
                │   │   ├── Notification.java
                │   │   ├── NotificationRepository.java
                │   │   └── ...
                │   └── listener/
                │       └── NotificationDomainEventListener.java  # Lắng nghe Spring Events thông báo
                │
                ├── moderation/                  # 6. Kiểm duyệt nội dung, Từ cấm & Báo cáo vi phạm
                │   ├── api/
                │   │   ├── admin/
                │   │   │   └── AdminModerationController.java
                │   │   ├── dto/
                │   │   │   ├── ReportCreateRequest.java
                │   │   │   ├── ModerationAlertResponse.java
                │   │   │   └── ...
                │   │   ├── user/
                │   │   │   └── ReportController.java
                │   │   └── AdminModerationMapper.java
                │   ├── application/
                │   │   ├── ContentModerationService.java
                │   │   ├── ReportCreateService.java
                │   │   └── ...
                │   ├── broker/                  # Giao tiếp với AI Moderation Worker
                │   │   ├── ModerationTaskPayload.java
                │   │   ├── ModerationResultPayload.java
                │   │   └── ...
                │   └── domain/
                │       ├── BannedWord.java
                │       ├── ModerationAlert.java
                │       └── ...
                │
                └── audit/                       # 7. Nhật ký quản trị & Thống kê Dashboard
                    ├── api/
                    │   ├── admin/
                    │   │   ├── AdminAuditLogController.java
                    │   │   └── AdminDashboardController.java
                    │   ├── dto/
                    │   │   ├── AdminAuditLogResponse.java
                    │   │   ├── DashboardOverviewResponse.java
                    │   │   └── ...
                    │   └── AdminAuditLogMapper.java
                    ├── application/
                    │   ├── AdminAuditLogService.java
                    │   └── DashboardQueryService.java
                    ├── domain/
                    │   ├── AdminAuditLog.java
                    │   ├── AuditActionEnum.java
                    │   └── ...
                    └── listener/
                        └── AuditLogEventListener.java     # Tự động ghi Audit Log qua AuditLogEvent
```
