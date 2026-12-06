package domain

import "encoding/json"

// Đích STOMP/WebSocket khớp với RealtimeDestinations.java và contracts/realtime/outbound-push-event.json
const (
	DestUserNotifications   = "/queue/notifications"
	DestUserControl         = "/queue/control"
	DestGlobalNotifications = "/topic/notifications.global"
	DestRoomMessagesPrefix  = "/topic/rooms."
	DestPresence            = "/topic/presence"
)

// Các tên sự kiện inbound chuẩn khớp với InboundEventType.java và contracts/realtime/inbound-client-event.json
const (
	InboundEventMessage     = "MESSAGE"
	InboundEventTypingStart = "TYPING_START"
	InboundEventTypingStop  = "TYPING_STOP"
	InboundEventReadReceipt = "READ_RECEIPT"
	InboundEventPing        = "PING"
)

// Các tên sự kiện điều khiển phiên khớp với ControlRealtimeEvents.java
const (
	RealtimeEventForceDisconnect = "FORCE_DISCONNECT"
)

// WebSocketPayload khớp với com.dienxoaychieu.chat.core.realtime.transport.RealtimePayload
type WebSocketPayload struct {
	Event     string          `json:"event"`
	Data      json.RawMessage `json:"data"`
	Timestamp string          `json:"timestamp"`
}

// OutboundPushEvent khớp với contracts/realtime/outbound-push-event.json và RealtimePushEvent.java
type OutboundPushEvent struct {
	Destination string           `json:"destination"`
	Usernames   []string         `json:"usernames"`
	Broadcast   bool             `json:"broadcast"`
	Payload     WebSocketPayload `json:"payload"`
}

// InboundPayload khớp với InboundEnvelope.Payload trong core-spring (chứa event + data)
type InboundPayload struct {
	Event string          `json:"event"`
	Data  json.RawMessage `json:"data,omitempty"`
}

// InboundClientEvent khớp với contracts/realtime/inbound-client-event.json và InboundEnvelope.java
type InboundClientEvent struct {
	EventID   string         `json:"eventId,omitempty"`
	Type      FrameType      `json:"type,omitempty"`
	UserID    *int64         `json:"userId,omitempty"`
	Username  string         `json:"username"`
	RoomID    *int64         `json:"roomId,omitempty"`
	Payload   InboundPayload `json:"payload"`
	Timestamp string         `json:"timestamp,omitempty"`
}

// PresenceEvent khớp với contracts/presence/presence-event.json trên kênh chat:presence
type PresenceEvent struct {
	Username     string `json:"username"`
	Online       bool   `json:"online"`
	LastActiveAt string `json:"lastActiveAt,omitempty"`
}
