package domain

import "encoding/json"

// EventContractVersion là phiên bản hợp đồng sự kiện WebSocket dùng chung giữa Go Gateway và FE.
const EventContractVersion = "1.0.0"

// Đích STOMP/WebSocket khớp với RealtimeDestinations.java và contracts/realtime/outbound-push-event.json.
const (
	DestUserNotifications   = "/queue/notifications"
	DestUserControl         = "/queue/control"
	DestGlobalNotifications = "/topic/notifications.global"
	DestRoomMessagesPrefix  = "/topic/rooms."
	DestPresence            = "/topic/presence"
)

// Các tên sự kiện inbound chuẩn khớp với InboundEventType.java và contracts/realtime/inbound-client-event.json.
const (
	InboundEventMessage     = "MESSAGE"
	InboundEventTypingStart = "TYPING_START"
	InboundEventTypingStop  = "TYPING_STOP"
	InboundEventReadReceipt = "READ_RECEIPT"
	InboundEventPing        = "PING"
)

// OutboundEventType định danh chuẩn tên các sự kiện WebSocket đẩy xuống cho FE.
type OutboundEventType string

const (
	// Nhóm tin nhắn & tương tác phòng chat (MessageRealtimeEvents.java)
	OutboundEventTypingStart             OutboundEventType = "TYPING_START"
	OutboundEventTypingStop              OutboundEventType = "TYPING_STOP"
	OutboundEventNewMessage              OutboundEventType = "NEW_MESSAGE"
	OutboundEventMessageUpdated          OutboundEventType = "MESSAGE_UPDATED"
	OutboundEventMessageDeleted          OutboundEventType = "MESSAGE_DELETED"
	OutboundEventMessageReactionUpdated  OutboundEventType = "MESSAGE_REACTION_UPDATED"
	OutboundEventMessagePinned           OutboundEventType = "MESSAGE_PINNED"
	OutboundEventMessageUnpinned         OutboundEventType = "MESSAGE_UNPINNED"

	// Nhóm thông báo (NotificationRealtimeEvents.java)
	OutboundEventNewNotification              OutboundEventType = "NEW_NOTIFICATION"
	OutboundEventNotificationUpdated          OutboundEventType = "NOTIFICATION_UPDATED"
	OutboundEventNotificationRead             OutboundEventType = "NOTIFICATION_READ"
	OutboundEventNotificationDeleted          OutboundEventType = "NOTIFICATION_DELETED"
	OutboundEventNotificationsReadAll         OutboundEventType = "NOTIFICATIONS_READ_ALL"
	OutboundEventRoomMessageNotificationsRead OutboundEventType = "ROOM_MESSAGE_NOTIFICATIONS_READ"

	// Nhóm trạng thái trực tuyến (PresenceRealtimeEvents.java)
	OutboundEventUserOnline  OutboundEventType = "USER_ONLINE"
	OutboundEventUserOffline OutboundEventType = "USER_OFFLINE"

	// Nhóm điều khiển phiên & hệ thống Gateway (ControlRealtimeEvents.java)
	OutboundEventForceDisconnect OutboundEventType = "FORCE_DISCONNECT"
	OutboundEventPong            OutboundEventType = "PONG"
	OutboundEventError           OutboundEventType = "ERROR"
)

// RealtimeEventForceDisconnect giữ tên hằng số chuỗi tương thích với code hiện hữu.
const RealtimeEventForceDisconnect = "FORCE_DISCONNECT"

// NotificationTargetType khớp với NotificationTargetEnum.java.
type NotificationTargetType string

const (
	NotificationTargetSpecific NotificationTargetType = "SPECIFIC"
	NotificationTargetAll      NotificationTargetType = "ALL"
)

// NotificationType khớp với NotificationTypeEnum.java.
type NotificationType string

const (
	NotificationTypeFriendRequest     NotificationType = "FRIEND_REQUEST"
	NotificationTypeFriendAccepted    NotificationType = "FRIEND_ACCEPTED"
	NotificationTypeGroupInvite       NotificationType = "GROUP_INVITE"
	NotificationTypeNewMessage        NotificationType = "NEW_MESSAGE"
	NotificationTypeMention           NotificationType = "MENTION"
	NotificationTypeAdminAnnouncement NotificationType = "ADMIN_ANNOUNCEMENT"
	NotificationTypeSystem            NotificationType = "SYSTEM"
)

// NotificationStatus khớp với NotificationStatusEnum.java.
type NotificationStatus string

const (
	NotificationStatusNone     NotificationStatus = "NONE"
	NotificationStatusPending  NotificationStatus = "PENDING"
	NotificationStatusAccepted NotificationStatus = "ACCEPTED"
	NotificationStatusRejected NotificationStatus = "REJECTED"
	NotificationStatusCanceled NotificationStatus = "CANCELED"
)

// ReactionAction định danh hành động thả hoặc gỡ cảm xúc tin nhắn.
type ReactionAction string

const (
	ReactionActionAdded   ReactionAction = "ADDED"
	ReactionActionRemoved ReactionAction = "REMOVED"
)

// WebSocketPayload khớp với com.dienxoaychieu.chat.core.realtime.transport.RealtimePayload.
type WebSocketPayload struct {
	Version   string          `json:"version,omitempty" description:"Phiên bản schema hợp đồng sự kiện WebSocket"`
	Event     string          `json:"event" required:"true" description:"Tên sự kiện realtime"`
	Data      json.RawMessage `json:"data" required:"true" description:"Dữ liệu chi tiết theo từng loại sự kiện"`
	Timestamp string          `json:"timestamp" required:"true" format:"date-time" description:"Thời điểm phát sinh sự kiện (ISO-8601)"`
}

// OutboundPushEvent khớp với contracts/realtime/outbound-push-event.json và RealtimePushEvent.java.
type OutboundPushEvent struct {
	Destination string           `json:"destination" required:"true" description:"Kênh đích WebSocket/STOMP"`
	Usernames   []string         `json:"usernames" required:"true" description:"Danh sách username nhận (rỗng khi broadcast=true)"`
	Broadcast   bool             `json:"broadcast" required:"true" description:"True nếu phát tới toàn bộ client hoặc thành viên phòng"`
	Payload     WebSocketPayload `json:"payload" required:"true" description:"Gói dữ liệu đẩy xuống WebSocket client"`
}

// InboundPayload khớp với InboundEnvelope.Payload trong core-spring (chứa event + data).
type InboundPayload struct {
	Event string          `json:"event" required:"true" enum:"MESSAGE,TYPING_START,TYPING_STOP,READ_RECEIPT,PING" description:"Tên sự kiện inbound"`
	Data  json.RawMessage `json:"data,omitempty" description:"Dữ liệu chi tiết kèm theo sự kiện"`
}

// InboundClientEvent khớp với contracts/realtime/inbound-client-event.json và InboundEnvelope.java.
type InboundClientEvent struct {
	EventID   string         `json:"eventId,omitempty" description:"Mã định danh sự kiện do Go Gateway tạo"`
	Type      FrameType      `json:"type,omitempty" description:"Loại frame từ Go Gateway"`
	UserID    *int64         `json:"userId,omitempty" description:"ID người dùng gắn từ JWT"`
	Username  string         `json:"username" required:"true" description:"Username đã xác thực từ JWT subject"`
	RoomID    *int64         `json:"roomId,omitempty" description:"ID phòng chat liên quan"`
	Payload   InboundPayload `json:"payload" required:"true" description:"Nội dung sự kiện chuyển tiếp tới core-spring"`
	Timestamp string         `json:"timestamp,omitempty" format:"date-time" description:"Thời điểm phát sinh sự kiện"`
}

// PresenceEvent khớp với contracts/presence/presence-event.json trên kênh chat:presence.
type PresenceEvent struct {
	Username     string `json:"username" required:"true" description:"Username đã xác thực"`
	Online       bool   `json:"online" required:"true" description:"Trạng thái online/offline"`
	LastActiveAt string `json:"lastActiveAt,omitempty" format:"date-time" description:"Thời điểm hoạt động cuối cùng"`
}

// ReactionUserPayload mô tả người dùng đã thả cảm xúc lên tin nhắn (khớp ReactionUserDto).
type ReactionUserPayload struct {
	UserID   int64   `json:"userId" required:"true" description:"ID người dùng"`
	Username string  `json:"username" required:"true" description:"Tên đăng nhập"`
	Name     string  `json:"name" required:"true" description:"Tên hiển thị"`
	Avatar   *string `json:"avatar" description:"URL ảnh đại diện"`
}

// MessageReactionSummary thống kê từng loại emoji trên một tin nhắn (khớp MessageReactionSummary.java).
type MessageReactionSummary struct {
	Emoji                string                `json:"emoji" required:"true" description:"Biểu tượng cảm xúc"`
	Count                int64                 `json:"count" required:"true" description:"Số lượt thả cảm xúc"`
	ReactedByCurrentUser bool                  `json:"reactedByCurrentUser" required:"true" description:"Người dùng hiện tại đã thả cảm xúc này chưa"`
	Users                []ReactionUserPayload `json:"users" required:"true" description:"Danh sách người dùng đã thả cảm xúc"`
}

// MessagePayload là payload chuẩn của các sự kiện NEW_MESSAGE, MESSAGE_UPDATED, MESSAGE_DELETED (khớp MessageResponse.java).
type MessagePayload struct {
	ID               int64                    `json:"id" required:"true" description:"ID tin nhắn"`
	RoomID           int64                    `json:"roomId" required:"true" description:"ID phòng chat"`
	SenderID         *int64                   `json:"senderId" description:"ID người gửi"`
	SenderName       string                   `json:"senderName" required:"true" description:"Tên hiển thị người gửi"`
	SenderAvatar     *string                  `json:"senderAvatar" description:"Ảnh đại diện người gửi"`
	Type             MessageType              `json:"type" required:"true" enum:"TEXT,IMAGE,VIDEO,AUDIO,FILE,SYSTEM" description:"Loại tin nhắn"`
	Content          *string                  `json:"content" description:"Nội dung tin nhắn"`
	FileURL          *string                  `json:"fileUrl" description:"Đường dẫn tệp đính kèm"`
	FileName         *string                  `json:"fileName,omitempty" description:"Tên tệp đính kèm"`
	FileSize         *int64                   `json:"fileSize,omitempty" description:"Kích thước tệp (bytes)"`
	MimeType         *string                  `json:"mimeType,omitempty" description:"MIME type của tệp"`
	ReplyToID        *int64                   `json:"replyToId" description:"ID tin nhắn được trả lời"`
	ReplyToContent   *string                  `json:"replyToContent" description:"Nội dung trích dẫn tin nhắn gốc"`
	MentionedUserIDs []int64                  `json:"mentionedUserIds,omitempty" description:"Danh sách userId được nhắc tên"`
	IsEdited         *bool                    `json:"isEdited,omitempty" description:"Tin nhắn đã chỉnh sửa chưa"`
	EditedAt         *string                  `json:"editedAt,omitempty" format:"date-time" description:"Thời điểm chỉnh sửa cuối"`
	IsForwarded      *bool                    `json:"isForwarded,omitempty" description:"Tin nhắn chuyển tiếp"`
	IsDeleted        bool                     `json:"isDeleted" required:"true" description:"Tin nhắn đã bị thu hồi/xóa"`
	CreatedAt        string                   `json:"createdAt" required:"true" format:"date-time" description:"Thời điểm tạo"`
	UpdatedAt        string                   `json:"updatedAt" required:"true" format:"date-time" description:"Thời điểm cập nhật"`
	Reactions        []MessageReactionSummary `json:"reactions,omitempty" description:"Danh sách cảm xúc trên tin nhắn"`
}

// MessageReactionEventPayload là payload sự kiện MESSAGE_REACTION_UPDATED (khớp MessageReactionEventPayload.java).
type MessageReactionEventPayload struct {
	MessageID     int64                    `json:"messageId" required:"true" description:"ID tin nhắn"`
	RoomID        int64                    `json:"roomId" required:"true" description:"ID phòng chat"`
	ActorUserID   int64                    `json:"actorUserId" required:"true" description:"ID người thực hiện"`
	ActorUsername string                   `json:"actorUsername" required:"true" description:"Username người thực hiện"`
	Emoji         string                   `json:"emoji" required:"true" description:"Emoji được thêm hoặc gỡ"`
	Action        ReactionAction           `json:"action" required:"true" enum:"ADDED,REMOVED" description:"Hành động ADDED hoặc REMOVED"`
	Reactions     []MessageReactionSummary `json:"reactions" required:"true" description:"Tổng hợp cảm xúc mới nhất của tin nhắn"`
}

// PinnedMessagePayload là payload sự kiện MESSAGE_PINNED (khớp PinnedMessageResponse.java).
type PinnedMessagePayload struct {
	ID             int64          `json:"id" required:"true" description:"ID bản ghi ghim"`
	RoomID         int64          `json:"roomId" required:"true" description:"ID phòng chat"`
	Message        MessagePayload `json:"message" required:"true" description:"Thông tin tin nhắn được ghim"`
	PinnedByUserID *int64         `json:"pinnedByUserId" description:"ID người ghim"`
	PinnedByName   *string        `json:"pinnedByName" description:"Tên người ghim"`
	PinnedAt       string         `json:"pinnedAt" required:"true" format:"date-time" description:"Thời điểm ghim"`
}

// MessageUnpinnedPayload là payload sự kiện MESSAGE_UNPINNED (khớp MessageUnpinnedPayload.java).
type MessageUnpinnedPayload struct {
	RoomID    int64 `json:"roomId" required:"true" description:"ID phòng chat"`
	MessageID int64 `json:"messageId" required:"true" description:"ID tin nhắn vừa bỏ ghim"`
}

// TypingEventPayload là payload sự kiện TYPING_START / TYPING_STOP (khớp TypingEventPayload.java).
type TypingEventPayload struct {
	RoomID int64  `json:"roomId" required:"true" description:"ID phòng chat"`
	UserID int64  `json:"userId" required:"true" description:"ID người đang nhập"`
	Name   string `json:"name" required:"true" description:"Tên hiển thị người đang nhập"`
}

// NotificationPayload là payload sự kiện NEW_NOTIFICATION, NOTIFICATION_UPDATED, NOTIFICATION_READ, NOTIFICATION_DELETED (khớp NotificationResponse.java).
type NotificationPayload struct {
	ID           int64                   `json:"id" required:"true" description:"ID thông báo"`
	SenderID     *int64                  `json:"senderId" description:"ID người gửi"`
	SenderName   *string                 `json:"senderName" description:"Tên người gửi"`
	SenderAvatar *string                 `json:"senderAvatar" description:"Ảnh đại diện người gửi"`
	TargetType   *NotificationTargetType `json:"targetType" enum:"SPECIFIC,ALL" description:"Phạm vi người nhận"`
	Type         NotificationType        `json:"type" required:"true" enum:"FRIEND_REQUEST,FRIEND_ACCEPTED,GROUP_INVITE,NEW_MESSAGE,MENTION,ADMIN_ANNOUNCEMENT,SYSTEM" description:"Loại thông báo"`
	Status       NotificationStatus      `json:"status" required:"true" enum:"NONE,PENDING,ACCEPTED,REJECTED,CANCELED" description:"Trạng thái phản hồi"`
	Title        *string                 `json:"title" description:"Tiêu đề thông báo"`
	Content      string                  `json:"content" required:"true" description:"Nội dung thông báo"`
	RoomID       *int64                  `json:"roomId" description:"ID phòng liên quan"`
	IsRead       bool                    `json:"isRead" required:"true" description:"Đã đọc hay chưa"`
	ReadAt       *string                 `json:"readAt" format:"date-time" description:"Thời điểm đọc"`
	CreatedAt    string                  `json:"createdAt" required:"true" format:"date-time" description:"Thời điểm tạo"`
	UpdatedAt    string                  `json:"updatedAt" required:"true" format:"date-time" description:"Thời điểm cập nhật"`
}

// NotificationUnreadCountPayload là payload sự kiện NOTIFICATIONS_READ_ALL (khớp NotificationUnreadCountResponse.java).
type NotificationUnreadCountPayload struct {
	UnreadCount int64 `json:"unreadCount" required:"true" description:"Số thông báo chưa đọc còn lại"`
}

// PresenceUpdatePayload là payload sự kiện USER_ONLINE / USER_OFFLINE (khớp PresenceUpdate.java).
type PresenceUpdatePayload struct {
	UserID       int64   `json:"userId" required:"true" description:"ID người dùng"`
	Username     string  `json:"username" required:"true" description:"Username người dùng"`
	Online       bool    `json:"online" required:"true" description:"true nếu online, false nếu offline"`
	LastActiveAt *string `json:"lastActiveAt" format:"date-time" description:"Thời điểm hoạt động gần nhất"`
}

// ForceDisconnectPayload là payload sự kiện FORCE_DISCONNECT trên /queue/control (khớp ForceDisconnectPayload.java).
type ForceDisconnectPayload struct {
	UserID   int64  `json:"userId" required:"true" description:"ID người dùng bị ngắt kết nối"`
	Username string `json:"username" required:"true" description:"Username bị ngắt kết nối"`
	Reason   string `json:"reason" required:"true" description:"Lý do ngắt kết nối bắt buộc"`
}

// ErrorPayload là payload sự kiện ERROR do Go Gateway trả về cho client.
type ErrorPayload struct {
	Message string `json:"message" required:"true" description:"Thông báo lỗi từ Gateway"`
}

// TypedSocketEnvelope là envelope chuẩn cho các sự kiện WebSocket có payload định kiểu rõ ràng (dùng để sinh AsyncAPI & TypeScript).
type TypedSocketEnvelope[T any] struct {
	Version   string            `json:"version,omitempty" description:"Phiên bản hợp đồng sự kiện"`
	Event     OutboundEventType `json:"event" required:"true" description:"Tên sự kiện WebSocket"`
	Data      T                 `json:"data" required:"true" description:"Dữ liệu chi tiết của sự kiện"`
	Timestamp string            `json:"timestamp" required:"true" format:"date-time" description:"Thời điểm phát sinh sự kiện"`
}

// TypedClientFrame là frame chuẩn gửi từ FE lên Go Gateway (dùng để sinh AsyncAPI & TypeScript).
type TypedClientFrame[T any] struct {
	Type        FrameType `json:"type" required:"true" description:"Loại frame từ client"`
	RoomID      *int64    `json:"roomId,omitempty" description:"ID phòng chat"`
	Destination string    `json:"destination,omitempty" description:"Đích kênh tùy chọn"`
	Payload     *T        `json:"payload,omitempty" description:"Payload định kiểu theo loại frame"`
}
