# WebSocket realtime events

REST remains the write API. A successful database transaction publishes a realtime event only after commit; clients use WebSocket subscriptions to receive updates.

## Connection

- WebSocket endpoint: `/ws`
- SockJS fallback: `/ws`
- STOMP `CONNECT` header: `Authorization: Bearer <access-token>`
- The simple broker sends a heartbeat every 15 seconds.

The refresh token is not accepted for WebSocket authentication. A connection without a valid access token is rejected.

## Subscriptions

| Destination | Events |
| --- | --- |
| `/user/queue/notifications` | Notifications and read/delete state for the signed-in user |
| `/topic/notifications.global` | Admin notifications addressed to all users |
| `/topic/rooms.{roomId}` | New and recalled messages in a room; the user must be a room member |
| `/topic/presence` | Online/offline transitions |

Subscribing to any other destination is rejected. Client STOMP `SEND` frames are also rejected; use REST endpoints to write data.

## Payload format

Every event uses the same envelope:

```json
{
  "event": "NEW_MESSAGE",
  "data": {},
  "timestamp": "2026-11-29T12:00:00"
}
```

Message events use `NEW_MESSAGE` and `MESSAGE_DELETED`, with a `MessageResponse` in `data`. Notification events use `NEW_NOTIFICATION`, `NOTIFICATION_UPDATED`, `NOTIFICATION_READ`, `NOTIFICATION_DELETED`, `NOTIFICATIONS_READ_ALL`, and `ROOM_MESSAGE_NOTIFICATIONS_READ`. Presence uses `USER_ONLINE` and `USER_OFFLINE`.

## Writing data

- Create text messages through `POST /api/v1/messages` with JSON or multipart form data.
- Upload message media through `POST /api/v1/messages` as `multipart/form-data`; upload the file in the `fileUrl` field.
- Create friend requests and admin notifications through their existing `/api/v1/notifications/...` REST endpoints.
- Marking a room's last-read message also marks that room's aggregated message notification as read and emits a realtime state event.

The in-memory simple broker is suitable for a single application instance. Multi-instance deployments need a shared broker relay so all instances can deliver events to connected clients.
