package domain

import "encoding/json"

// WebSocketPayload khớp với com.dienxoaychieu.chat.core.websocket.WebSocketPayload
type WebSocketPayload struct {
	Event     string          `json:"event"`
	Data      json.RawMessage `json:"data"`
	Timestamp string          `json:"timestamp"`
}

// OutboundPushEvent khớp với contracts/outbound-push-event.json và WebSocketPushEvent.java
type OutboundPushEvent struct {
	Destination string           `json:"destination"`
	Usernames   []string         `json:"usernames"`
	Broadcast   bool             `json:"broadcast"`
	Payload     WebSocketPayload `json:"payload"`
}

// InboundClientEvent khớp với contracts/inbound-client-event.json
type InboundClientEvent struct {
	EventID   string          `json:"eventId"`
	Type      FrameType       `json:"type"`
	UserID    *int64          `json:"userId,omitempty"`
	Username  string          `json:"username"`
	RoomID    *int64          `json:"roomId,omitempty"`
	Payload   json.RawMessage `json:"payload,omitempty"`
	Timestamp string          `json:"timestamp"`
}

// PresenceEvent đồng bộ trạng thái Online/Offline lên kênh chat:presence
type PresenceEvent struct {
	Username     string `json:"username"`
	Online       bool   `json:"online"`
	LastActiveAt string `json:"lastActiveAt"`
}
