package broker

import (
	"context"
	"encoding/json"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/redis/go-redis/v9"
)

const defaultInboundStreamMaxLen = int64(10000)

type InboundPublisher struct {
	redis  *redis.Client
	stream string
	maxLen int64
}

func NewInboundPublisher(redis *redis.Client, stream string, maxLen int64) *InboundPublisher {
	if maxLen <= 0 {
		maxLen = defaultInboundStreamMaxLen
	}
	return &InboundPublisher{
		redis:  redis,
		stream: stream,
		maxLen: maxLen,
	}
}

func (p *InboundPublisher) PublishInbound(ctx context.Context, event domain.InboundClientEvent) error {
	raw, err := json.Marshal(event)
	if err != nil {
		return err
	}
	return p.redis.XAdd(ctx, &redis.XAddArgs{
		Stream: p.stream,
		MaxLen: p.maxLen,
		Approx: true,
		Values: map[string]any{
			"event": string(raw),
		},
	}).Err()
}
