# Cấu trúc thư mục (`backend/core-spring`)

## 1. Tổng quan kiến trúc (`com.dienxoaychieu.chat`)

- **`config/`**: Cấu hình ứng dụng (`AppProperties`, `JpaAuditingConfig`, `ModelMapperConfig`, `OpenApiConfig`, `RedisConfig`, `WebConfig`).
- **`security/`**: Xác thực & phân quyền JWT (`SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`, `UserDetailsServiceImpl`).
- **`core/`**: Phần lõi dùng chung toàn hệ thống (đã hợp nhất `common` và `core`): `broker/`, `constants/`, `converters/`, `dtos/` (`SuccessResponse`, `ErrorResponse`), `entities/`, `enums/`, `exceptions/`, `interfaces/` (`ICreate`, `IDelete`, `IRestore`, `ISearch`, `IUpdate`, `IVerification`), `realtime/`, `repositories/`, `services/` (nhóm theo từng module xử lý), `validators/`.
- **`modules/user/`**: Phân hệ người dùng cuối tổ chức theo tầng (`controllers/v1/`, `dtos/`, `handlers/`, `helpers/`, `mappers/`, `services/`, `validators/`).
- **`modules/admin/`**: Phân hệ quản trị (`ADMIN` / `DEV`) tổ chức theo tầng (`controllers/v1/`, `dtos/`, `helpers/`, `mappers/`, `services/`, `validators/`).

---

## 2. Cây thư mục chi tiết (`src/`)

```text
src/
├── main
│   ├── java
│   │   └── com
│   │       └── dienxoaychieu
│   │           └── chat
│   │               ├── config
│   │               │   ├── AppProperties.java
│   │               │   ├── JpaAuditingConfig.java
│   │               │   ├── ModelMapperConfig.java
│   │               │   ├── OpenApiConfig.java
│   │               │   ├── RedisConfig.java
│   │               │   └── WebConfig.java
│   │               ├── core
│   │               │   ├── broker
│   │               │   │   ├── handlers
│   │               │   │   │   └── InboundPingHandler.java
│   │               │   │   ├── BrokerConstants.java
│   │               │   │   ├── InboundBrokerEvent.java
│   │               │   │   ├── InboundEnvelope.java
│   │               │   │   ├── RedisInboundConsumer.java
│   │               │   │   ├── RedisModerationProducer.java
│   │               │   │   ├── RedisModerationResultConsumer.java
│   │               │   │   ├── RedisOutboundPublisher.java
│   │               │   │   └── RedisPresenceService.java
│   │               │   ├── constants
│   │               │   │   └── AppConstants.java
│   │               │   ├── converters
│   │               │   │   ├── AbstractEnumConverter.java
│   │               │   │   ├── LongListConverter.java
│   │               │   │   ├── MemberRoleConverter.java
│   │               │   │   ├── MemberStatusConverter.java
│   │               │   │   ├── MessageTypeConverter.java
│   │               │   │   ├── ModerationActionConverter.java
│   │               │   │   ├── ModerationStatusConverter.java
│   │               │   │   ├── ModerationTargetTypeConverter.java
│   │               │   │   ├── NotificationStatusConverter.java
│   │               │   │   ├── NotificationTargetConverter.java
│   │               │   │   ├── NotificationTypeConverter.java
│   │               │   │   ├── RoleConverter.java
│   │               │   │   ├── RoomTypeConverter.java
│   │               │   │   ├── StringToNotificationTypeConverter.java
│   │               │   │   ├── VerificationTypeConverter.java
│   │               │   │   └── ViolationCategoryConverter.java
│   │               │   ├── dtos
│   │               │   │   ├── ErrorResponse.java
│   │               │   │   └── SuccessResponse.java
│   │               │   ├── entities
│   │               │   │   ├── AdminAuditLog.java
│   │               │   │   ├── BannedWord.java
│   │               │   │   ├── Contact.java
│   │               │   │   ├── Message.java
│   │               │   │   ├── MessageReaction.java
│   │               │   │   ├── ModerationAlert.java
│   │               │   │   ├── Notification.java
│   │               │   │   ├── NotificationRecipient.java
│   │               │   │   ├── PinnedMessage.java
│   │               │   │   ├── Room.java
│   │               │   │   ├── RoomDetail.java
│   │               │   │   ├── RoomInvite.java
│   │               │   │   ├── User.java
│   │               │   │   └── VerificationToken.java
│   │               │   ├── enums
│   │               │   │   ├── AuditActionEnum.java
│   │               │   │   ├── MemberRoleEnum.java
│   │               │   │   ├── MemberStatusEnum.java
│   │               │   │   ├── MessageTypeEnum.java
│   │               │   │   ├── ModerationActionEnum.java
│   │               │   │   ├── ModerationStatusEnum.java
│   │               │   │   ├── ModerationTargetTypeEnum.java
│   │               │   │   ├── NotificationStatusEnum.java
│   │               │   │   ├── NotificationTargetEnum.java
│   │               │   │   ├── NotificationTypeEnum.java
│   │               │   │   ├── RoleEnum.java
│   │               │   │   ├── RoomTypeEnum.java
│   │               │   │   ├── VerificationTypeEnum.java
│   │               │   │   └── ViolationCategoryEnum.java
│   │               │   ├── exceptions
│   │               │   │   ├── BadRequestException.java
│   │               │   │   ├── DuplicateResourceException.java
│   │               │   │   ├── ForbiddenException.java
│   │               │   │   ├── GlobalExceptionHandler.java
│   │               │   │   ├── InvalidCredentialsException.java
│   │               │   │   └── ResourceNotFoundException.java
│   │               │   ├── interfaces
│   │               │   │   ├── ICreate.java
│   │               │   │   ├── IDelete.java
│   │               │   │   ├── IRestore.java
│   │               │   │   ├── ISearch.java
│   │               │   │   ├── IUpdate.java
│   │               │   │   └── IVerification.java
│   │               │   ├── realtime
│   │               │   │   ├── PresenceUpdate.java
│   │               │   │   ├── RealtimeDestinations.java
│   │               │   │   ├── RealtimeEventPublisher.java
│   │               │   │   ├── RealtimeEvents.java
│   │               │   │   ├── RealtimePayload.java
│   │               │   │   └── RealtimePushEvent.java
│   │               │   ├── repositories
│   │               │   │   ├── AdminAuditLogRepository.java
│   │               │   │   ├── BannedWordRepository.java
│   │               │   │   ├── ContactRepository.java
│   │               │   │   ├── MessageReactionRepository.java
│   │               │   │   ├── MessageRepository.java
│   │               │   │   ├── ModerationAlertRepository.java
│   │               │   │   ├── NotificationRecipientRepository.java
│   │               │   │   ├── NotificationRepository.java
│   │               │   │   ├── PinnedMessageRepository.java
│   │               │   │   ├── RoomDetailRepository.java
│   │               │   │   ├── RoomInviteRepository.java
│   │               │   │   ├── RoomRepository.java
│   │               │   │   ├── UserRepository.java
│   │               │   │   └── VerificationTokenRepository.java
│   │               │   ├── services
│   │               │   │   ├── mail
│   │               │   │   │   └── MailService.java
│   │               │   │   ├── message
│   │               │   │   │   ├── BaseMessageRealtimeService.java
│   │               │   │   │   └── BaseMessageService.java
│   │               │   │   ├── moderation
│   │               │   │   │   └── ContentModerationService.java
│   │               │   │   ├── notification
│   │               │   │   │   └── BaseNotificationRealtimeService.java
│   │               │   │   ├── realtime
│   │               │   │   │   └── BaseRealtimeService.java
│   │               │   │   ├── room
│   │               │   │   │   └── BaseRoomService.java
│   │               │   │   ├── storage
│   │               │   │   │   └── LocalFileStorageService.java
│   │               │   │   ├── user
│   │               │   │   │   ├── BaseUserService.java
│   │               │   │   │   └── UserSessionControlService.java
│   │               │   │   └── verification
│   │               │   │       ├── AbstractVerificationService.java
│   │               │   │       ├── PasswordResetVerificationService.java
│   │               │   │       ├── RegisterVerificationService.java
│   │               │   │       └── SetPasswordVerificationService.java
│   │               │   └── validators
│   │               │       ├── ByteSignatureMatcher.java
│   │               │       ├── FileMagicBytesDetector.java
│   │               │       ├── FileSecurityScanner.java
│   │               │       ├── ImageFileValidator.java
│   │               │       ├── MediaSignatureDetector.java
│   │               │       └── MessageFileValidator.java
│   │               ├── modules
│   │               │   ├── admin
│   │               │   │   ├── controllers/v1
│   │               │   │   │   ├── AdminAuditLogController.java
│   │               │   │   │   ├── AdminDashboardController.java
│   │               │   │   │   ├── AdminModerationController.java
│   │               │   │   │   ├── AdminNotificationController.java
│   │               │   │   │   ├── AdminRoomController.java
│   │               │   │   │   └── AdminUserController.java
│   │               │   │   ├── dtos/ (audit, dashboard, moderation, notification, room, user)
│   │               │   │   ├── helpers/ (moderation, notification)
│   │               │   │   ├── mappers/ (AdminAuditLogMapper, AdminModerationMapper, AdminNotificationMapper, AdminRoomMapper, AdminUserMapper)
│   │               │   │   ├── services/ (audit, dashboard, moderation, notification, room, user)
│   │               │   │   └── validators/ (AdminTargetUserValidator.java)
│   │               │   └── user
│   │               │       ├── controllers/v1
│   │               │       │   ├── AuthController.java
│   │               │       │   ├── ContactController.java
│   │               │       │   ├── MessageController.java
│   │               │       │   ├── NotificationController.java
│   │               │       │   ├── PresenceController.java
│   │               │       │   ├── ReportController.java
│   │               │       │   ├── RoomController.java
│   │               │       │   ├── RoomInviteController.java
│   │               │       │   ├── RoomMemberController.java
│   │               │       │   ├── RoomPinController.java
│   │               │       │   └── UserController.java
│   │               │       ├── dtos/ (auth, contact, message, notification, presence, report, room/{invite,member,pin}, user)
│   │               │       ├── handlers/ (message, room)
│   │               │       ├── helpers/ (message, notification, room)
│   │               │       ├── mappers/ (AuthMapper, ContactMapper, MessageMapper, NotificationMapper, RoomInviteMapper, RoomMapper, UserMapper)
│   │               │       ├── services/ (auth, contact, message, notification, presence, report, room/{invite,member,pin}, user)
│   │               │       └── validators/ (PrivateRoomBlockValidator.java, RoomLockValidator.java)
│   │               ├── security
│   │               │   ├── JwtAuthenticationFilter.java
│   │               │   ├── JwtService.java
│   │               │   ├── SecurityConfig.java
│   │               │   └── UserDetailsServiceImpl.java
│   │               └── ChatApplication.java
│   └── resources
│       ├── application.properties
│       └── example.application.properties
└── test
    └── java/com/dienxoaychieu/chat/ChatApplicationTests.java
```
