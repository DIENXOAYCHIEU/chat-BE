package domain

import "encoding/json"

// FrameType định danh loại gói tin WebSocket gửi/nhận trên endpoint /ws.
type FrameType string

const (
	FrameMessage     FrameType = "MESSAGE"
	FrameTyping      FrameType = "TYPING"
	FrameTypingStart FrameType = "TYPING_START"
	FrameTypingStop  FrameType = "TYPING_STOP"
	FrameReadReceipt FrameType = "READ_RECEIPT"
	FramePing        FrameType = "PING"
	FramePong        FrameType = "PONG"
	FrameSubscribe   FrameType = "SUBSCRIBE"
	FrameUnsubscribe FrameType = "UNSUBSCRIBE"
	FrameError       FrameType = "ERROR"
)

// MessageType định danh loại nội dung tin nhắn khớp với MessageTypeEnum.java.
type MessageType string

const (
	MessageTypeText   MessageType = "TEXT"
	MessageTypeImage  MessageType = "IMAGE"
	MessageTypeVideo  MessageType = "VIDEO"
	MessageTypeAudio  MessageType = "AUDIO"
	MessageTypeFile   MessageType = "FILE"
	MessageTypeSystem MessageType = "SYSTEM"
)

// ClientFrame là gói tin JSON nhận từ WebSocket client (/ws).
type ClientFrame struct {
	Type        FrameType       `json:"type" required:"true" description:"Loại frame từ client (MESSAGE, TYPING_START, TYPING_STOP, READ_RECEIPT, PING, SUBSCRIBE, UNSUBSCRIBE)"`
	RoomID      *int64          `json:"roomId,omitempty" description:"ID phòng chat liên quan đến frame"`
	Destination string          `json:"destination,omitempty" description:"Đích kênh tùy chọn"`
	Payload     json.RawMessage `json:"payload,omitempty" description:"Payload chi tiết theo từng loại frame"`
}

// TypingPayload là payload cũ cho frame TYPING.
type TypingPayload struct {
	Typing bool `json:"typing" description:"true nếu đang nhập, false nếu dừng nhập"`
}

// InboundMessagePayload là payload gửi tin nhắn mới qua WebSocket frame MESSAGE.
type InboundMessagePayload struct {
	Type             MessageType `json:"type" required:"true" enum:"TEXT,IMAGE,VIDEO,AUDIO,FILE,SYSTEM" description:"Loại tin nhắn"`
	Content          *string     `json:"content,omitempty" description:"Nội dung văn bản tin nhắn"`
	ReplyToID        *int64      `json:"replyToId,omitempty" description:"ID tin nhắn được trả lời"`
	MentionedUserIDs []int64     `json:"mentionedUserIds,omitempty" description:"Danh sách userId được nhắc tên (@mention)"`
}

// InboundReadReceiptPayload là payload đánh dấu đã đọc tin nhắn qua WebSocket frame READ_RECEIPT.
type InboundReadReceiptPayload struct {
	LastReadMessageID int64 `json:"lastReadMessageId" required:"true" description:"ID tin nhắn cuối cùng đã đọc trong phòng"`
}
