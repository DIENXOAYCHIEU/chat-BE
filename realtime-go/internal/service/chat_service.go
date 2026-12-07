package service

import (
	"context"
	"encoding/json"
	"errors"
	"log/slog"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/google/uuid"
)

// ClientError đại diện cho lỗi hợp lệ/quyền hạn cần phản hồi trực tiếp về WebSocket client.
type ClientError struct {
	Message string
}

func (e *ClientError) Error() string {
	return e.Message
}

// ChatService điều phối nghiệp vụ inbound từ WebSocket client: kiểm tra quyền phòng, đăng ký phòng và đẩy sự kiện vào broker.
type ChatService struct {
	subscriptions domain.RoomSubscriptionManager
	publisher     domain.EventPublisher
	roomReader    domain.RoomMembershipReader
	presence      *PresenceService
	log           *slog.Logger
}

func NewChatService(
	subscriptions domain.RoomSubscriptionManager,
	publisher domain.EventPublisher,
	roomReader domain.RoomMembershipReader,
	presence *PresenceService,
	log *slog.Logger,
) *ChatService {
	return &ChatService{
		subscriptions: subscriptions,
		publisher:     publisher,
		roomReader:    roomReader,
		presence:      presence,
		log:           log,
	}
}

// SubscribeRoom kiểm tra quyền thành viên trước khi đăng ký nhận broadcast của phòng chat.
func (s *ChatService) SubscribeRoom(ctx context.Context, username string, roomID *int64) error {
	if roomID == nil {
		return nil
	}
	if err := s.ensureRoomMember(ctx, username, roomID, "forbidden room subscription"); err != nil {
		return err
	}
	s.subscriptions.SubscribeRoom(username, *roomID)
	return nil
}

// UnsubscribeRoom hủy đăng ký nhận broadcast của phòng chat cho user.
func (s *ChatService) UnsubscribeRoom(username string, roomID *int64) {
	if roomID == nil {
		return
	}
	s.subscriptions.UnsubscribeRoom(username, *roomID)
}

// HandleTyping xử lý cả frame TYPING cũ (TypingPayload) lẫn TYPING_START / TYPING_STOP chuẩn.
func (s *ChatService) HandleTyping(
	ctx context.Context,
	userID int64,
	username string,
	frame domain.ClientFrame,
) (string, error) {
	if err := s.ensureRoomMember(ctx, username, frame.RoomID, "forbidden typing event"); err != nil {
		return "", err
	}

	var eventName string
	switch frame.Type {
	case domain.FrameTyping:
		var typingPayload domain.TypingPayload
		if err := json.Unmarshal(frame.Payload, &typingPayload); err != nil {
			return "", &ClientError{Message: "invalid typing payload"}
		}
		eventName = domain.InboundEventTypingStop
		if typingPayload.Typing {
			eventName = domain.InboundEventTypingStart
		}
	case domain.FrameTypingStart:
		eventName = domain.InboundEventTypingStart
	case domain.FrameTypingStop:
		eventName = domain.InboundEventTypingStop
	default:
		return "", &ClientError{Message: "unsupported typing frame"}
	}

	if err := s.publishInbound(ctx, userID, username, frame.Type, frame.RoomID, eventName, nil); err != nil {
		return "", err
	}
	return eventName, nil
}

// HandleMessage kiểm tra quyền thành viên và đẩy sự kiện tin nhắn mới vào broker.
func (s *ChatService) HandleMessage(
	ctx context.Context,
	userID int64,
	username string,
	frame domain.ClientFrame,
) error {
	if err := s.ensureRoomMember(ctx, username, frame.RoomID, "forbidden room action"); err != nil {
		return err
	}
	return s.publishInbound(ctx, userID, username, frame.Type, frame.RoomID, domain.InboundEventMessage, frame.Payload)
}

// HandleReadReceipt kiểm tra quyền thành viên và đẩy sự kiện đã đọc tin nhắn vào broker.
func (s *ChatService) HandleReadReceipt(
	ctx context.Context,
	userID int64,
	username string,
	frame domain.ClientFrame,
) error {
	if err := s.ensureRoomMember(ctx, username, frame.RoomID, "forbidden room action"); err != nil {
		return err
	}
	return s.publishInbound(ctx, userID, username, frame.Type, frame.RoomID, domain.InboundEventReadReceipt, frame.Payload)
}

// HandlePing làm mới trạng thái presence và đẩy best-effort PING event vào broker.
func (s *ChatService) HandlePing(ctx context.Context, userID int64, username string) {
	if s.presence != nil {
		s.presence.Heartbeat(ctx, username)
	}
	if s.publisher == nil {
		return
	}
	event := buildInboundEvent(userID, username, domain.FramePing, nil, domain.InboundEventPing, nil)
	if err := s.publisher.PublishInbound(ctx, event); err != nil && s.log != nil {
		s.log.Debug("failed to publish best-effort inbound event", "event", domain.InboundEventPing, "error", err, "username", username)
	}
}

func (s *ChatService) ensureRoomMember(ctx context.Context, username string, roomID *int64, forbiddenMsg string) error {
	if roomID == nil {
		return &ClientError{Message: "roomId is required"}
	}
	if s.roomReader == nil {
		return &ClientError{Message: forbiddenMsg}
	}
	isMember, err := s.roomReader.IsMember(ctx, *roomID, username)
	if err != nil || !isMember {
		return &ClientError{Message: forbiddenMsg}
	}
	return nil
}

func (s *ChatService) publishInbound(
	ctx context.Context,
	userID int64,
	username string,
	frameType domain.FrameType,
	roomID *int64,
	eventName string,
	data json.RawMessage,
) error {
	if s.publisher == nil {
		return errors.New("event publisher is not configured")
	}
	event := buildInboundEvent(userID, username, frameType, roomID, eventName, data)
	if err := s.publisher.PublishInbound(ctx, event); err != nil {
		if s.log != nil {
			s.log.Error("failed to publish inbound event", "event", eventName, "error", err, "username", username)
		}
		return &ClientError{Message: "failed to enqueue event"}
	}
	return nil
}

func buildInboundEvent(
	userID int64,
	username string,
	frameType domain.FrameType,
	roomID *int64,
	eventName string,
	data json.RawMessage,
) domain.InboundClientEvent {
	var userIDPtr *int64
	if userID > 0 {
		uid := userID
		userIDPtr = &uid
	}
	return domain.InboundClientEvent{
		EventID:  uuid.NewString(),
		Type:     frameType,
		UserID:   userIDPtr,
		Username: username,
		RoomID:   roomID,
		Payload: domain.InboundPayload{
			Event: eventName,
			Data:  data,
		},
		Timestamp: time.Now().Format(time.RFC3339),
	}
}
