package ws

import (
	"context"
	"encoding/json"
	"errors"
	"log/slog"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/service"
	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
)

type Handler struct {
	chat        *service.ChatService
	rateLimiter *RateLimiter
	metrics     *metrics.Metrics
	log         *slog.Logger
}

func NewHandler(
	chat *service.ChatService,
	rateLimiter *RateLimiter,
	m *metrics.Metrics,
	log *slog.Logger,
) *Handler {
	return &Handler{
		chat:        chat,
		rateLimiter: rateLimiter,
		metrics:     m,
		log:         log,
	}
}

func (h *Handler) HandleFrame(client *Client, raw []byte) {
	var frame domain.ClientFrame
	if err := json.Unmarshal(raw, &frame); err != nil {
		h.metrics.ObserveDropped("invalid_frame")
		h.sendError(client, "invalid frame json")
		return
	}

	ctx, cancel := context.WithTimeout(context.Background(), 3*time.Second)
	defer cancel()

	switch frame.Type {
	case domain.FrameSubscribe:
		if err := h.chat.SubscribeRoom(ctx, client.Username, frame.RoomID); err != nil {
			h.handleServiceError(client, err)
			return
		}
		h.metrics.ObserveInbound(string(domain.FrameSubscribe))

	case domain.FrameUnsubscribe:
		h.chat.UnsubscribeRoom(client.Username, frame.RoomID)
		h.metrics.ObserveInbound(string(domain.FrameUnsubscribe))

	case domain.FrameTyping, domain.FrameTypingStart, domain.FrameTypingStop:
		if h.rateLimiter != nil && !h.rateLimiter.AllowTyping(client.Username) {
			h.metrics.ObserveDropped("rate_limited")
			return
		}
		eventName, err := h.chat.HandleTyping(ctx, client.UserID, client.Username, frame)
		if err != nil {
			h.handleServiceError(client, err)
			return
		}
		h.metrics.ObserveInbound(eventName)

	case domain.FrameMessage:
		if h.rateLimiter != nil && !h.rateLimiter.AllowMessage(client.Username) {
			h.metrics.ObserveDropped("rate_limited")
			h.sendError(client, "rate limit exceeded: slow down")
			return
		}
		if err := h.chat.HandleMessage(ctx, client.UserID, client.Username, frame); err != nil {
			h.handleServiceError(client, err)
			return
		}
		h.metrics.ObserveInbound(domain.InboundEventMessage)

	case domain.FrameReadReceipt:
		if err := h.chat.HandleReadReceipt(ctx, client.UserID, client.Username, frame); err != nil {
			h.handleServiceError(client, err)
			return
		}
		h.metrics.ObserveInbound(domain.InboundEventReadReceipt)

	case domain.FramePing:
		h.chat.HandlePing(ctx, client.UserID, client.Username)
		h.metrics.ObserveInbound(domain.InboundEventPing)
		pong, _ := json.Marshal(domain.WebSocketPayload{
			Version:   domain.EventContractVersion,
			Event:     string(domain.OutboundEventPong),
			Data:      json.RawMessage("null"),
			Timestamp: time.Now().Format(time.RFC3339),
		})
		client.Enqueue(pong)

	default:
		h.metrics.ObserveDropped("unsupported_frame")
		h.sendError(client, "unsupported frame type")
	}
}

func (h *Handler) handleServiceError(client *Client, err error) {
	var clientErr *service.ClientError
	if errors.As(err, &clientErr) {
		h.metrics.ObserveDropped("rejected")
		h.sendError(client, clientErr.Message)
		return
	}
	if h.log != nil {
		h.log.Error("chat service failed", "username", client.Username, "error", err)
	}
	h.metrics.ObserveDropped("internal_error")
	h.sendError(client, "internal gateway error")
}

func (h *Handler) sendError(client *Client, message string) {
	dataBytes, _ := json.Marshal(domain.ErrorPayload{Message: message})
	errBytes, _ := json.Marshal(domain.WebSocketPayload{
		Version:   domain.EventContractVersion,
		Event:     string(domain.OutboundEventError),
		Data:      dataBytes,
		Timestamp: time.Now().Format(time.RFC3339),
	})
	client.Enqueue(errBytes)
}
