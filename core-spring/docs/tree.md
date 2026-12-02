# Cấu trúc thư mục (`backend/core-spring`)

## 1. Tổng quan kiến trúc phân lớp (`com.dienxoaychieu.chat`)

- **`config/`**: Cấu hình ứng dụng (`AppProperties`, `ModelMapperConfig`, `OpenApiConfig`, `RedisConfig`, `WebConfig`, `WebSocketConfig`).
- **`security/`**: Bảo mật & xác thực JWT/WebSocket (`SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`, `UserDetailsServiceImpl`, `WebSocketAuthInterceptor`).
- **`common/`**: Thành phần dùng chung phi nghiệp vụ (`constants/`, `enums/`, `converters/` Spring `Converter<S, T>`, `dtos/` `SuccessResponse`/`ErrorResponse`, `interfaces/` CRUD/Validate chung, `utils/`, `validators/`).
- **`core/`**: Phần lõi nghiệp vụ dùng chung giữa các module (`entities/`, `converters/` JPA `AttributeConverter`, `repositories/`, `exceptions/`, `interfaces/`, `services/` `BaseUserService`/`BaseRoomService`/`BaseMessageService`/`LocalFileStorageService`/`MailService`, `websocket/`, và `broker/` cầu nối Redis Pub/Sub & Stream với Go Realtime Gateway).
- **`modules/user/`**: Tách biệt hoàn toàn luồng dành cho người dùng cuối (`controllers/rest/`, `controllers/ws/`, `dtos/`, `interfaces/`, `mappers/`, `services/`, `validators/`).
- **`modules/admin/`**: Tách biệt hoàn toàn luồng quản trị (`controllers/`, `dtos/`, `interfaces/`, `mappers/`, `services/`, `validators/`).

---

## 2. Cây thư mục chi tiết

```text
core-spring/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── docs/
│   ├── admin-dashboard.md
│   ├── admin-moderation.md
│   ├── admin-notification.md
│   ├── admin-user.md
│   ├── auth.md
│   ├── chat-typing.md
│   ├── contacts.md
│   ├── messages.md
│   ├── notifications.md
│   ├── README.md
│   ├── realtime-events.md
│   ├── room-members.md
│   ├── rooms.md
│   ├── tree.md
│   ├── users.md
│   └── websocket.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── dienxoaychieu/
│   │   │           └── chat/
│   │   │               ├── common/
│   │   │               │   ├── constants/
│   │   │               │   │   └── AppConstants.java
│   │   │               │   ├── converters/
│   │   │               │   │   └── StringToNotificationTypeConverter.java
│   │   │               │   ├── dtos/
│   │   │               │   │   ├── ErrorResponse.java
│   │   │               │   │   └── SuccessResponse.java
│   │   │               │   ├── enums/
│   │   │               │   │   ├── MemberRoleEnum.java
│   │   │               │   │   ├── MessageTypeEnum.java
│   │   │               │   │   ├── ModerationActionEnum.java
│   │   │               │   │   ├── ModerationStatusEnum.java
│   │   │               │   │   ├── ModerationTargetTypeEnum.java
│   │   │               │   │   ├── NotificationStatusEnum.java
│   │   │               │   │   ├── NotificationTargetEnum.java
│   │   │               │   │   ├── NotificationTypeEnum.java
│   │   │               │   │   ├── RoleEnum.java
│   │   │               │   │   ├── RoomTypeEnum.java
│   │   │               │   │   └── ViolationCategoryEnum.java
│   │   │               │   ├── interfaces/
│   │   │               │   │   ├── ICreate.java
│   │   │               │   │   ├── IDelete.java
│   │   │               │   │   ├── IRestore.java
│   │   │               │   │   ├── ISearch.java
│   │   │               │   │   ├── IUpdate.java
│   │   │               │   │   └── IValidate.java
│   │   │               │   ├── utils/
│   │   │               │   └── validators/
│   │   │               │       └── ImageFileValidator.java
│   │   │               ├── config/
│   │   │               │   ├── AppProperties.java
│   │   │               │   ├── ModelMapperConfig.java
│   │   │               │   ├── OpenApiConfig.java
│   │   │               │   ├── RedisConfig.java
│   │   │               │   ├── WebConfig.java
│   │   │               │   └── WebSocketConfig.java
│   │   │               ├── core/
│   │   │               │   ├── broker/
│   │   │               │   │   ├── RedisInboundConsumer.java
│   │   │               │   │   ├── RedisOutboundPublisher.java
│   │   │               │   │   └── RedisPresenceService.java
│   │   │               │   ├── converters/
│   │   │               │   │   ├── AbstractEnumConverter.java
│   │   │               │   │   ├── MemberRoleConverter.java
│   │   │               │   │   ├── MessageTypeConverter.java
│   │   │               │   │   ├── ModerationActionConverter.java
│   │   │               │   │   ├── ModerationStatusConverter.java
│   │   │               │   │   ├── ModerationTargetTypeConverter.java
│   │   │               │   │   ├── NotificationStatusConverter.java
│   │   │               │   │   ├── NotificationTargetConverter.java
│   │   │               │   │   ├── NotificationTypeConverter.java
│   │   │               │   │   ├── RoleConverter.java
│   │   │               │   │   ├── RoomTypeConverter.java
│   │   │               │   │   └── ViolationCategoryConverter.java
│   │   │               │   ├── entities/
│   │   │               │   │   ├── BannedWord.java
│   │   │               │   │   ├── Contact.java
│   │   │               │   │   ├── Message.java
│   │   │               │   │   ├── ModerationAlert.java
│   │   │               │   │   ├── Notification.java
│   │   │               │   │   ├── NotificationRecipient.java
│   │   │               │   │   ├── PasswordResetToken.java
│   │   │               │   │   ├── Room.java
│   │   │               │   │   ├── RoomDetail.java
│   │   │               │   │   └── User.java
│   │   │               │   ├── exceptions/
│   │   │               │   │   ├── BadRequestException.java
│   │   │               │   │   ├── DuplicateResourceException.java
│   │   │               │   │   ├── ForbiddenException.java
│   │   │               │   │   ├── GlobalExceptionHandler.java
│   │   │               │   │   ├── InvalidCredentialsException.java
│   │   │               │   │   └── ResourceNotFoundException.java
│   │   │               │   ├── interfaces/
│   │   │               │   │   ├── IBaseMessageService.java
│   │   │               │   │   ├── IBaseRoomService.java
│   │   │               │   │   ├── IBaseUserService.java
│   │   │               │   │   ├── IFileStorage.java
│   │   │               │   │   └── IMail.java
│   │   │               │   ├── repositories/
│   │   │               │   │   ├── BannedWordRepository.java
│   │   │               │   │   ├── ContactRepository.java
│   │   │               │   │   ├── MessageRepository.java
│   │   │               │   │   ├── ModerationAlertRepository.java
│   │   │               │   │   ├── NotificationRecipientRepository.java
│   │   │               │   │   ├── NotificationRepository.java
│   │   │               │   │   ├── PasswordResetTokenRepository.java
│   │   │               │   │   ├── RoomDetailRepository.java
│   │   │               │   │   ├── RoomRepository.java
│   │   │               │   │   └── UserRepository.java
│   │   │               │   ├── services/
│   │   │               │   │   ├── BaseMessageService.java
│   │   │               │   │   ├── BaseRoomService.java
│   │   │               │   │   ├── BaseUserService.java
│   │   │               │   │   ├── LocalFileStorageService.java
│   │   │               │   │   └── MailService.java
│   │   │               │   └── websocket/
│   │   │               │       ├── PresenceUpdate.java
│   │   │               │       ├── WebSocketDestinations.java
│   │   │               │       ├── WebSocketEventListener.java
│   │   │               │       ├── WebSocketEventPublisher.java
│   │   │               │       ├── WebSocketEvents.java
│   │   │               │       ├── WebSocketPayload.java
│   │   │               │       ├── WebSocketPresenceListener.java
│   │   │               │       └── WebSocketPushEvent.java
│   │   │               ├── modules/
│   │   │               │   ├── admin/
│   │   │               │   │   ├── controllers/
│   │   │               │   │   │   ├── AdminDashboardController.java
│   │   │               │   │   │   ├── AdminModerationController.java
│   │   │               │   │   │   ├── AdminNotificationController.java
│   │   │               │   │   │   └── AdminUserController.java
│   │   │               │   │   ├── dtos/
│   │   │               │   │   │   ├── dashboard/
│   │   │               │   │   │   │   ├── DashboardOverviewResponse.java
│   │   │               │   │   │   │   ├── GrowthStatResponse.java
│   │   │               │   │   │   │   └── StorageStatResponse.java
│   │   │               │   │   │   ├── moderation/
│   │   │               │   │   │   │   ├── AdminModerationMessageResponse.java
│   │   │               │   │   │   │   ├── AdminRoomLockRequest.java
│   │   │               │   │   │   │   ├── BannedWordCreateRequest.java
│   │   │               │   │   │   │   ├── BannedWordResponse.java
│   │   │               │   │   │   │   ├── ModerationAlertDetailResponse.java
│   │   │               │   │   │   │   ├── ModerationAlertResponse.java
│   │   │               │   │   │   │   └── ModerationResolveRequest.java
│   │   │               │   │   │   ├── notification/
│   │   │               │   │   │   │   ├── AdminNotificationBroadcastResponse.java
│   │   │               │   │   │   │   ├── AdminNotificationCreateRequest.java
│   │   │               │   │   │   │   └── AdminNotificationResponse.java
│   │   │               │   │   │   └── user/
│   │   │               │   │   │       ├── AdminUpdateUserRoleRequest.java
│   │   │               │   │   │       ├── AdminUpdateUserStatusRequest.java
│   │   │               │   │   │       ├── AdminUserDetailResponse.java
│   │   │               │   │   │       ├── AdminUserFilterRequest.java
│   │   │               │   │   │       └── AdminUserResponse.java
│   │   │               │   │   ├── interfaces/
│   │   │               │   │   │   ├── IQueryAdminDashboard.java
│   │   │               │   │   │   ├── IQueryAdminModeration.java
│   │   │               │   │   │   ├── IQueryAdminNotification.java
│   │   │               │   │   │   └── IQueryAdminUser.java
│   │   │               │   │   ├── mappers/
│   │   │               │   │   │   ├── AdminModerationMapper.java
│   │   │               │   │   │   ├── AdminNotificationMapper.java
│   │   │               │   │   │   └── AdminUserMapper.java
│   │   │               │   │   ├── services/
│   │   │               │   │   │   ├── dashboard/
│   │   │               │   │   │   │   └── DashboardQueryService.java
│   │   │               │   │   │   ├── moderation/
│   │   │               │   │   │   │   ├── AdminDeleteMessageService.java
│   │   │               │   │   │   │   ├── AdminRoomLockService.java
│   │   │               │   │   │   │   ├── BannedWordCreateService.java
│   │   │               │   │   │   │   ├── BannedWordDeleteService.java
│   │   │               │   │   │   │   ├── ModerationQueryService.java
│   │   │               │   │   │   │   └── ModerationResolveService.java
│   │   │               │   │   │   ├── notification/
│   │   │               │   │   │   │   ├── helper/
│   │   │               │   │   │   │   │   └── AdminNotificationRealtimeHelper.java
│   │   │               │   │   │   │   ├── AdminNotificationCreateService.java
│   │   │               │   │   │   │   ├── AdminNotificationQueryService.java
│   │   │               │   │   │   │   └── AdminRevokeNotificationService.java
│   │   │               │   │   │   └── user/
│   │   │               │   │   │       ├── AdminDeleteUserService.java
│   │   │               │   │   │       ├── AdminForceLogoutService.java
│   │   │               │   │   │       ├── AdminRestoreUserService.java
│   │   │               │   │   │       ├── AdminUpdateUserRoleService.java
│   │   │               │   │   │       ├── AdminUpdateUserStatusService.java
│   │   │               │   │   │       └── AdminUserQueryService.java
│   │   │               │   │   └── validators/
│   │   │               │   │       └── AdminTargetUserValidator.java
│   │   │               │   └── user/
│   │   │               │       ├── controllers/
│   │   │               │       │   ├── rest/
│   │   │               │       │   │   ├── AuthController.java
│   │   │               │       │   │   ├── ContactController.java
│   │   │               │       │   │   ├── MessageController.java
│   │   │               │       │   │   ├── NotificationController.java
│   │   │               │       │   │   ├── RoomController.java
│   │   │               │       │   │   ├── RoomMemberController.java
│   │   │               │       │   │   └── UserController.java
│   │   │               │       │   └── ws/
│   │   │               │       │       └── ChatTypingController.java
│   │   │               │       ├── dtos/
│   │   │               │       │   ├── auth/
│   │   │               │       │   │   ├── AuthResult.java
│   │   │               │       │   │   ├── ForgotPasswordRequest.java
│   │   │               │       │   │   ├── LoginRequest.java
│   │   │               │       │   │   ├── LoginResponse.java
│   │   │               │       │   │   ├── RegisterRequest.java
│   │   │               │       │   │   └── ResetPasswordRequest.java
│   │   │               │       │   ├── contact/
│   │   │               │       │   │   ├── ContactBlockRequest.java
│   │   │               │       │   │   ├── ContactCreateRequest.java
│   │   │               │       │   │   ├── ContactFavoriteRequest.java
│   │   │               │       │   │   ├── ContactFriendRequest.java
│   │   │               │       │   │   ├── ContactLastMessageRequest.java
│   │   │               │       │   │   └── ContactResponse.java
│   │   │               │       │   ├── message/
│   │   │               │       │   │   ├── MessageCreateRequest.java
│   │   │               │       │   │   ├── MessageResponse.java
│   │   │               │       │   │   ├── TypingEventPayload.java
│   │   │               │       │   │   └── TypingRequest.java
│   │   │               │       │   ├── notification/
│   │   │               │       │   │   ├── NotificationRespondRequest.java
│   │   │               │       │   │   ├── NotificationResponse.java
│   │   │               │       │   │   └── NotificationUnreadCountResponse.java
│   │   │               │       │   ├── room/
│   │   │               │       │   │   ├── RoomCreateRequest.java
│   │   │               │       │   │   ├── RoomMemberResponse.java
│   │   │               │       │   │   ├── RoomResponse.java
│   │   │               │       │   │   ├── RoomUpdateAvtRequest.java
│   │   │               │       │   │   ├── RoomUpdateBgRequest.java
│   │   │               │       │   │   ├── RoomUpdateIsMutedRequest.java
│   │   │               │       │   │   ├── RoomUpdateLastMsgDtRequest.java
│   │   │               │       │   │   ├── RoomUpdateLastMsgRequest.java
│   │   │               │       │   │   ├── RoomUpdateMemberRequest.java
│   │   │               │       │   │   ├── RoomUpdateNameRequest.java
│   │   │               │       │   │   └── RoomUpdateRoleRequest.java
│   │   │               │       │   └── user/
│   │   │               │       │       ├── ChangePasswordRequest.java
│   │   │               │       │       ├── UpdateProfileRequest.java
│   │   │               │       │       ├── UserDto.java
│   │   │               │       │       └── UserSearchRequest.java
│   │   │               │       ├── interfaces/
│   │   │               │       │   ├── IAuth.java
│   │   │               │       │   ├── IQueryContact.java
│   │   │               │       │   ├── IQueryMessage.java
│   │   │               │       │   ├── IQueryNotification.java
│   │   │               │       │   └── IQueryRoom.java
│   │   │               │       ├── mappers/
│   │   │               │       │   ├── AuthMapper.java
│   │   │               │       │   ├── ContactMapper.java
│   │   │               │       │   ├── MessageMapper.java
│   │   │               │       │   ├── NotificationMapper.java
│   │   │               │       │   ├── RoomMapper.java
│   │   │               │       │   └── UserMapper.java
│   │   │               │       ├── services/
│   │   │               │       │   ├── auth/
│   │   │               │       │   │   └── AuthService.java
│   │   │               │       │   ├── contact/
│   │   │               │       │   │   ├── ContactCreateService.java
│   │   │               │       │   │   ├── ContactDeleteService.java
│   │   │               │       │   │   ├── ContactQueryService.java
│   │   │               │       │   │   ├── ContactRestoreService.java
│   │   │               │       │   │   ├── ContactUpdateIsBlockedService.java
│   │   │               │       │   │   ├── ContactUpdateIsFavoriteService.java
│   │   │               │       │   │   ├── ContactUpdateIsFriendService.java
│   │   │               │       │   │   └── ContactUpdateLastMessageAtService.java
│   │   │               │       │   ├── message/
│   │   │               │       │   │   ├── helper/
│   │   │               │       │   │   │   └── MessageRealtimeHelper.java
│   │   │               │       │   │   ├── MessageCreateService.java
│   │   │               │       │   │   ├── MessageDeleteService.java
│   │   │               │       │   │   └── MessageQueryService.java
│   │   │               │       │   ├── notification/
│   │   │               │       │   │   ├── helper/
│   │   │               │       │   │   │   ├── NotificationContactHelper.java
│   │   │               │       │   │   │   ├── NotificationMessageHelper.java
│   │   │               │       │   │   │   ├── NotificationRealtimeHelper.java
│   │   │               │       │   │   │   └── NotificationStateHelper.java
│   │   │               │       │   │   ├── NotificationDeleteService.java
│   │   │               │       │   │   ├── NotificationFriendCancelService.java
│   │   │               │       │   │   ├── NotificationFriendCreateService.java
│   │   │               │       │   │   ├── NotificationFriendRespondService.java
│   │   │               │       │   │   ├── NotificationMarkAllReadService.java
│   │   │               │       │   │   ├── NotificationMarkReadService.java
│   │   │               │       │   │   └── NotificationQueryService.java
│   │   │               │       │   ├── room/
│   │   │               │       │   │   ├── helper/
│   │   │               │       │   │   │   ├── RoomCreationHelper.java
│   │   │               │       │   │   │   ├── RoomMemberManagementHelper.java
│   │   │               │       │   │   │   ├── RoomNotificationHelper.java
│   │   │               │       │   │   │   └── RoomResponseHelper.java
│   │   │               │       │   │   ├── RoomAddMemberService.java
│   │   │               │       │   │   ├── RoomCreateService.java
│   │   │               │       │   │   ├── RoomDeleteGroupService.java
│   │   │               │       │   │   ├── RoomDeleteMemberService.java
│   │   │               │       │   │   ├── RoomQueryService.java
│   │   │               │       │   │   ├── RoomUpdateAvtService.java
│   │   │               │       │   │   ├── RoomUpdateBgService.java
│   │   │               │       │   │   ├── RoomUpdateIsMutedService.java
│   │   │               │       │   │   ├── RoomUpdateLastMsgDtService.java
│   │   │               │       │   │   ├── RoomUpdateLastMsgService.java
│   │   │               │       │   │   ├── RoomUpdateMemberService.java
│   │   │               │       │   │   ├── RoomUpdateNameService.java
│   │   │               │       │   │   └── RoomUpdateRoleService.java
│   │   │               │       │   └── user/
│   │   │               │       │       ├── UserChangePasswordService.java
│   │   │               │       │       ├── UserCreateService.java
│   │   │               │       │       ├── UserForgotPasswordService.java
│   │   │               │       │       ├── UserResetPasswordService.java
│   │   │               │       │       ├── UserSearchService.java
│   │   │               │       │       ├── UserUpdateAvtService.java
│   │   │               │       │       ├── UserUpdateBgService.java
│   │   │               │       │       └── UserUpdateProfileService.java
│   │   │               │       └── validators/
│   │   │               │           ├── MessageBannedWordValidator.java
│   │   │               │           ├── RoomLockValidator.java
│   │   │               │           └── UserLockValidator.java
│   │   │               ├── security/
│   │   │               │   ├── JwtAuthenticationFilter.java
│   │   │               │   ├── JwtService.java
│   │   │               │   ├── SecurityConfig.java
│   │   │               │   ├── UserDetailsServiceImpl.java
│   │   │               │   └── WebSocketAuthInterceptor.java
│   │   │               └── ChatApplication.java
│   │   └── resources/
│   │       ├── application.properties (local, gitignored)
│   │       └── example.application.properties
│   └── test/
│       └── java/
│           └── com/
│               └── dienxoaychieu/
│                   └── chat/
│                       └── ChatApplicationTests.java
├── .gitattributes
├── Dockerfile
├── lombok.config
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```
