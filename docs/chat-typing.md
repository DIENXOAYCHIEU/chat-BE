# ChatTypingController (WebSocket / STOMP)

## Sự kiện trạng thái đang nhập tin nhắn (Typing Indicator)
- **Client gửi tới (Destination):** `/app/rooms/{roomId}/typing`
- **Client lắng nghe (Topic):** `/topic/rooms.{roomId}`
- **Client Payload (`TypingRequest`):**
```json
{
  "typing": true
}
```
- **Server Broadcast (`TYPING_START` / `TYPING_STOP`):**
```json
{
  "event": "TYPING_START",
  "data": {
    "roomId": 10,
    "userId": 1,
    "name": "Nguyễn Văn A"
  },
  "timestamp": "2026-12-01T22:45:00"
}
```