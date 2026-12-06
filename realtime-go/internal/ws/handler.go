package ws

import (
	"context"
	"encoding/json"
	"log/slog"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/google/uuid"
)

type Handler struct {
	hub        *Hub
	publisher  domain.EventPublisher
	presence   domain.PresenceStore
	roomReader domain.RoomMembershipReader
	log        *slog.Logger
}

func NewHandler(
	hub *Hub,
	publisher domain.EventPublisher,
	presence domain.PresenceStore,
	roomReader domain.RoomMembershipReader,
	log *slog.Logger,
) *Handler {
	return &Handler{
		hub:        hub,
		publisher:  publisher,
		presence:   presence,
		roomReader: roomReader,
		log:        log,
	}
}

func (h *Handler) HandleFrame(client *Client, raw []byte) {
	var frame domain.ClientFrame
	if err := json.Unmarshal(raw, &frame); err != nil {
		h.sendError(client, "invalid frame json")
		return
	}

	ctx, cancel := context.WithTimeout(context.Background(), 3*time.Second)
	defer cancel()

	switch frame.Type {
	case domain.FrameSubscribe:
		if frame.RoomID == nil {
			return
		}
		isMember, err := h.roomReader.IsMember(ctx, *frame.RoomID, client.Username)
		if err != nil || !isMember {
			h.sendError(client, "forbidden room subscription")
			return
		}
		h.hub.SubscribeRoom(client.Username, *frame.RoomID)

	case domain.FrameUnsubscribe:
		if frame.RoomID != nil {
			h.hub.UnsubscribeRoom(client.Username, *frame.RoomID)
		}

	case domain.FrameTyping:
		if !h.ensureRoomMember(ctx, client, frame.RoomID, "forbidden typing event") {
			return
		}
		var typingPayload domain.TypingPayload
		if err := json.Unmarshal(frame.Payload, &typingPayload); err != nil {
			h.sendError(client, "invalid typing payload")
			return
		}
		eventName := domain.InboundEventTypingStop
		if typingPayload.Typing {
			eventName = domain.InboundEventTypingStart
		}
		h.publishInbound(ctx, client, frame.Type, frame.RoomID, eventName, nil)

	case domain.FrameTypingStart:
		if !h.ensureRoomMember(ctx, client, frame.RoomID, "forbidden typing event") {
			return
		}
		h.publishInbound(ctx, client, frame.Type, frame.RoomID, domain.InboundEventTypingStart, nil)

	case domain.FrameTypingStop:
		if !h.ensureRoomMember(ctx, client, frame.RoomID, "forbidden typing event") {
			return
		}
		h.publishInbound(ctx, client, frame.Type, frame.RoomID, domain.InboundEventTypingStop, nil)

	case domain.FrameMessage:
		if !h.ensureRoomMember(ctx, client, frame.RoomID, "forbidden room action") {
			return
		}
		h.publishInbound(ctx, client, frame.Type, frame.RoomID, domain.InboundEventMessage, frame.Payload)

	case domain.FrameReadReceipt:
		if !h.ensureRoomMember(ctx, client, frame.RoomID, "forbidden room action") {
			return
		}
		h.publishInbound(ctx, client, frame.Type, frame.RoomID, domain.InboundEventReadReceipt, frame.Payload)

	case domain.FramePing:
		_ = h.presence.TouchPresence(ctx, client.Username)
		h.publishInboundBestEffort(ctx, client, frame.Type, nil, domain.InboundEventPing, nil)
		pong, _ := json.Marshal(domain.WebSocketPayload{
			Event:     string(domain.FramePong),
			Data:      json.RawMessage("null"),
			Timestamp: time.Now().Format(time.RFC3339),
		})
		client.Enqueue(pong)

	default:
		h.sendError(client, "unsupported frame type")
	}
}

func (h *Handler) ensureRoomMember(ctx context.Context, client *Client, roomID *int64, forbiddenMsg string) bool {
	if roomID == nil {
		h.sendError(client, "roomId is required")
		return false
	}
	isMember, err := h.roomReader.IsMember(ctx, *roomID, client.Username)
	if err != nil || !isMember {
		h.sendError(client, forbiddenMsg)
		return false
	}
	return true
}

func (h *Handler) publishInbound(
	ctx context.Context,
	client *Client,
	frameType domain.FrameType,
	roomID *int64,
	eventName string,
	data json.RawMessage,
) {
	event := buildInboundEvent(client, frameType, roomID, eventName, data)
	if err := h.publisher.PublishInbound(ctx, event); err != nil {
		h.log.Error("failed to publish inbound event", "event", eventName, "error", err, "username", client.Username)
		h.sendError(client, "failed to enqueue event")
	}
}

func (h *Handler) publishInboundBestEffort(
	ctx context.Context,
	client *Client,
	frameType domain.FrameType,
	roomID *int64,
	eventName string,
	data json.RawMessage,
) {
	event := buildInboundEvent(client, frameType, roomID, eventName, data)
	if err := h.publisher.PublishInbound(ctx, event); err != nil {
		h.log.Debug("failed to publish best-effort inbound event", "event", eventName, "error", err, "username", client.Username)
	}
}

func buildInboundEvent(
	client *Client,
	frameType domain.FrameType,
	roomID *int64,
	eventName string,
	data json.RawMessage,
) domain.InboundClientEvent {
	var userIDPtr *int64
	if client.UserID > 0 {
		uid := client.UserID
		userIDPtr = &uid
	}
	return domain.InboundClientEvent{
		EventID:  uuid.NewString(),
		Type:     frameType,
		UserID:   userIDPtr,
		Username: client.Username,
		RoomID:   roomID,
		Payload: domain.InboundPayload{
			Event: eventName,
			Data:  data,
		},
		Timestamp: time.Now().Format(time.RFC3339),
	}
}

func (h *Handler) sendError(client *Client, message string) {
	dataBytes, _ := json.Marshal(map[string]string{"message": message})
	errBytes, _ := json.Marshal(domain.WebSocketPayload{
		Event:     string(domain.FrameError),
		Data:      dataBytes,
		Timestamp: time.Now().Format(time.RFC3339),
	})
	client.Enqueue(errBytes)
}
