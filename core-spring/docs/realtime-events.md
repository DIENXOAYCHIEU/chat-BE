# Các sự kiện Realtime (`RealtimeEvents` & `RealtimePayload`)

Mọi sự kiện đẩy từ `core-spring` qua `chat:outbound` đều dùng cấu trúc `RealtimePayload`:

```json
{
  "event": "NEW_MESSAGE",
  "data": {},
  "timestamp": "2026-12-05T12:00:00"
}
```

## Danh sách sự kiện hỗ trợ (`RealtimeEvents`)

| Nhóm | Event | Kênh đích | Payload (`data`) |
| :--- | :--- | :--- | :--- |
| Tin nhắn | `NEW_MESSAGE`, `MESSAGE_UPDATED`, `MESSAGE_DELETED` | `/topic/rooms.{roomId}` | `MessageResponse` (hoặc `AdminModerationMessageResponse`) |
| Cảm xúc | `MESSAGE_REACTION_UPDATED` | `/topic/rooms.{roomId}` | `MessageReactionEventPayload` |
| Ghim tin | `MESSAGE_PINNED`, `MESSAGE_UNPINNED` | `/topic/rooms.{roomId}` | `PinnedMessageResponse` / payload bỏ ghim |
| Đang nhập | `TYPING_START`, `TYPING_STOP` | `/topic/rooms.{roomId}` | `TypingEventPayload` (`roomId`, `userId`, `name`) |
| Thông báo | `NEW_NOTIFICATION`, `NOTIFICATION_UPDATED`, `NOTIFICATION_READ`, `NOTIFICATION_DELETED` | `/queue/notifications` hoặc `/topic/notifications.global` | `NotificationResponse` / `AdminNotificationResponse` / payload xóa |
| Đọc thông báo | `NOTIFICATIONS_READ_ALL` | `/queue/notifications` | `NotificationUnreadCountResponse` |
| Đọc phòng chat | `ROOM_MESSAGE_NOTIFICATIONS_READ` | `/queue/notifications` | `roomId` (`Long`) |
| Hiện diện | `USER_ONLINE`, `USER_OFFLINE` | `/topic/presence` | `PresenceUpdate` (`userId`, `username`, `online`, `lastActiveAt`) |
| Điều khiển | `FORCE_DISCONNECT` | `/queue/control` | `userId`, `username`, `reason` |
