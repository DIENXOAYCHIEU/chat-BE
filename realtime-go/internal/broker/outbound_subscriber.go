package broker

import (
	"context"
	"encoding/json"
	"log/slog"
	"strconv"
	"strings"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/ws"
	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
	"github.com/redis/go-redis/v9"
)

type OutboundSubscriber struct {
	redis      *redis.Client
	channel    string
	hub        *ws.Hub
	roomReader domain.RoomMembershipReader
	metrics    *metrics.Metrics
	log        *slog.Logger
}

func NewOutboundSubscriber(
	redis *redis.Client,
	channel string,
	hub *ws.Hub,
	roomReader domain.RoomMembershipReader,
	m *metrics.Metrics,
	log *slog.Logger,
) *OutboundSubscriber {
	return &OutboundSubscriber{
		redis:      redis,
		channel:    channel,
		hub:        hub,
		roomReader: roomReader,
		metrics:    m,
		log:        log,
	}
}

func (s *OutboundSubscriber) Start(ctx context.Context) {
	for {
		if ctx.Err() != nil {
			return
		}
		if err := s.consumeLoop(ctx); err != nil && ctx.Err() == nil {
			s.log.Warn("outbound subscriber disconnected, reconnecting...", "channel", s.channel, "error", err)
			select {
			case <-time.After(2 * time.Second):
			case <-ctx.Done():
				return
			}
		}
	}
}

func (s *OutboundSubscriber) consumeLoop(ctx context.Context) error {
	pubsub := s.redis.Subscribe(ctx, s.channel)
	defer func() { _ = pubsub.Close() }()

	if _, err := pubsub.Receive(ctx); err != nil {
		return err
	}
	s.log.Info("subscribed to redis outbound channel", "channel", s.channel)

	ch := pubsub.Channel()
	for {
		select {
		case <-ctx.Done():
			return nil
		case msg, ok := <-ch:
			if !ok {
				return context.Canceled
			}
			s.handleMessage(ctx, msg.Payload)
		}
	}
}

func (s *OutboundSubscriber) handleMessage(ctx context.Context, raw string) {
	var event domain.OutboundPushEvent
	if err := json.Unmarshal([]byte(raw), &event); err != nil {
		s.metrics.ObserveDropped("invalid_outbound")
		s.log.Warn("failed to unmarshal outbound push event", "error", err)
		return
	}

	if event.Payload.Version == "" {
		event.Payload.Version = domain.EventContractVersion
	}

	payloadBytes, err := json.Marshal(event.Payload)
	if err != nil {
		s.metrics.ObserveDropped("marshal_error")
		s.log.Warn("failed to marshal outbound payload", "error", err)
		return
	}

	s.metrics.ObserveOutbound(event.Payload.Event)

	if !event.Broadcast {
		if len(event.Usernames) == 0 {
			return
		}
		if event.Destination == domain.DestUserControl && event.Payload.Event == domain.RealtimeEventForceDisconnect {
			for _, username := range event.Usernames {
				s.hub.DisconnectUser(username, payloadBytes)
			}
			return
		}
		s.hub.SendToUsers(event.Usernames, payloadBytes)
		return
	}

	if strings.HasPrefix(event.Destination, domain.DestRoomMessagesPrefix) {
		rawRoomID := strings.TrimPrefix(event.Destination, domain.DestRoomMessagesPrefix)
		roomID, parseErr := strconv.ParseInt(rawRoomID, 10, 64)
		if parseErr == nil {
			lookupCtx, cancel := context.WithTimeout(ctx, 2*time.Second)
			members, memErr := s.roomReader.GetRoomMembers(lookupCtx, roomID)
			cancel()
			if memErr == nil && len(members) > 0 {
				s.hub.SendToUsers(members, payloadBytes)
				return
			}
			s.hub.BroadcastToRoom(roomID, payloadBytes)
			return
		}
	}

	s.hub.BroadcastAll(payloadBytes)
}
