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
		if frame.RoomID == nil {
			return
		}
		isMember, err := h.roomReader.IsMember(ctx, *frame.RoomID, client.Username)
		if err != nil || !isMember {
			h.sendError(client, "forbidden typing event")
			return
		}
		var typingPayload domain.TypingPayload
		if err := json.Unmarshal(frame.Payload, &typingPayload); err != nil {
			return
		}
		h.broadcastTypingLocal(*frame.RoomID, client.Username, typingPayload.Typing)

	case domain.FrameMessage, domain.FrameReadReceipt:
		if frame.RoomID == nil {
			h.sendError(client, "roomId is required")
			return
		}
		isMember, err := h.roomReader.IsMember(ctx, *frame.RoomID, client.Username)
		if err != nil || !isMember {
			h.sendError(client, "forbidden room action")
			return
		}
		event := domain.InboundClientEvent{
			EventID:   uuid.NewString(),
			Type:      frame.Type,
			Username:  client.Username,
			RoomID:    frame.RoomID,
			Payload:   frame.Payload,
			Timestamp: time.Now().Format(time.RFC3339),
		}
		if err := h.publisher.PublishInbound(ctx, event); err != nil {
			h.log.Error("failed to publish inbound event", "error", err, "username", client.Username)
			h.sendError(client, "failed to enqueue event")
		}

	case domain.FramePing:
		_ = h.presence.SetOnline(ctx, client.Username)
		pong, _ := json.Marshal(map[string]any{
			"event":     domain.FramePong,
			"timestamp": time.Now().Format(time.RFC3339),
		})
		client.Enqueue(pong)

	default:
		h.sendError(client, "unsupported frame type")
	}
}

func (h *Handler) broadcastTypingLocal(roomID int64, username string, isTyping bool) {
	eventName := "TYPING_STOP"
	if isTyping {
		eventName = "TYPING_START"
	}
	dataBytes, _ := json.Marshal(domain.TypingBroadcastData{
		RoomID: roomID,
		Name:   username,
	})
	payloadBytes, err := json.Marshal(domain.WebSocketPayload{
		Event:     eventName,
		Data:      dataBytes,
		Timestamp: time.Now().Format(time.RFC3339),
	})
	if err != nil {
		return
	}
	h.hub.BroadcastToRoom(roomID, payloadBytes)
}

func (h *Handler) sendError(client *Client, message string) {
	errBytes, _ := json.Marshal(map[string]any{
		"event":     domain.FrameError,
		"message":   message,
		"timestamp": time.Now().Format(time.RFC3339),
	})
	client.Enqueue(errBytes)
}
