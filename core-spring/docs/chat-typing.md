# Trạng thái đang nhập tin nhắn (Typing Indicator)

Hệ thống hỗ trợ gửi tín hiệu đang nhập qua **Spring STOMP** (khi `app.realtime.spring-ws-enabled=true`) hoặc qua **Go Realtime Gateway** (khi `app.realtime.go-broker-enabled=true`).

## 1. Chế độ Spring STOMP (`ChatTypingController`)
- **Client gửi tới (Destination):** `/app/rooms/{roomId}/typing`
- **Client lắng nghe (Topic):** `/topic/rooms.{roomId}`
- **Client Payload (`TypingRequest`):**
```json
{
  "typing": true
}
```

## 2. Chế độ Go Realtime Gateway (`/ws`)
- **Client gửi JSON Frame:**
```json
{
  "type": "TYPING",
  "roomId": 10,
  "payload": {
    "typing": true
  }
}
```
> Ở chế độ này, Go Realtime Gateway kiểm tra quyền thành viên qua cache Redis (`room:members:{roomId}`) và phát trực tiếp tới các socket trong phòng mà không cần đi vòng qua Spring Boot.

## 3. Payload Server Broadcast (`TYPING_START` / `TYPING_STOP`)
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
