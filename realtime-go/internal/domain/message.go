package domain

import "encoding/json"

type FrameType string

const (
	FrameMessage     FrameType = "MESSAGE"
	FrameTyping      FrameType = "TYPING"
	FrameReadReceipt FrameType = "READ_RECEIPT"
	FramePing        FrameType = "PING"
	FramePong        FrameType = "PONG"
	FrameSubscribe   FrameType = "SUBSCRIBE"
	FrameUnsubscribe FrameType = "UNSUBSCRIBE"
	FrameError       FrameType = "ERROR"
)

// ClientFrame là gói tin JSON nhận từ WebSocket client
type ClientFrame struct {
	Type        FrameType       `json:"type"`
	RoomID      *int64          `json:"roomId,omitempty"`
	Destination string          `json:"destination,omitempty"`
	Payload     json.RawMessage `json:"payload,omitempty"`
}

type TypingPayload struct {
	Typing bool `json:"typing"`
}

type TypingBroadcastData struct {
	RoomID int64  `json:"roomId"`
	UserID int64  `json:"userId,omitempty"`
	Name   string `json:"name"`
}
