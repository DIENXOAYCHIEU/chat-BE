package broker

import (
	"context"
	"encoding/json"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/redis/go-redis/v9"
)

type InboundPublisher struct {
	redis  *redis.Client
	stream string
}

func NewInboundPublisher(redis *redis.Client, stream string) *InboundPublisher {
	return &InboundPublisher{
		redis:  redis,
		stream: stream,
	}
}

func (p *InboundPublisher) PublishInbound(ctx context.Context, event domain.InboundClientEvent) error {
	raw, err := json.Marshal(event)
	if err != nil {
		return err
	}
	return p.redis.XAdd(ctx, &redis.XAddArgs{
		Stream: p.stream,
		Values: map[string]any{
			"event": string(raw),
		},
	}).Err()
}
