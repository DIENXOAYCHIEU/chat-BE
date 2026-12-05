# Trạng thái đang nhập tin nhắn (Typing Indicator)

Luồng trạng thái đang nhập đi qua **Go Realtime Gateway (`/ws`)** và cầu nối Redis `chat:inbound` / `chat:outbound`.

## 1. Client gửi qua WebSocket (`/ws`)
```json
{
  "type": "TYPING",
  "roomId": 10,
  "payload": {
    "typing": true
  }
}
```
> `InboundTypingHandler` xử lý sự kiện `TYPING_START` / `TYPING_STOP` từ Redis Stream `chat:inbound`, kiểm tra thành viên phòng (`BaseRoomService.validateMemberInRoom`) và phát qua `MessageRealtimeHelper`.

## 2. Server Broadcast (`TYPING_START` / `TYPING_STOP`)
- **Kênh đích:** `/topic/rooms.{roomId}`
```json
{
  "event": "TYPING_START",
  "data": {
    "roomId": 10,
    "userId": 1,
    "name": "Nguyễn Văn A"
  },
  "timestamp": "2026-12-05T12:00:00"
}
```
