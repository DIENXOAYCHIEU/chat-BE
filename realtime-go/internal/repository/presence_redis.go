package repository

import (
	"context"
	"encoding/json"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/redis/go-redis/v9"
)

const (
	onlineUsersKey    = "presence:online"
	lastSeenKeyPrefix = "presence:last_seen:"
)

type PresenceRedisRepository struct {
	redis           *redis.Client
	presenceChannel string
}

func NewPresenceRedisRepository(redis *redis.Client, presenceChannel string) *PresenceRedisRepository {
	return &PresenceRedisRepository{
		redis:           redis,
		presenceChannel: presenceChannel,
	}
}

func (r *PresenceRedisRepository) SetOnline(ctx context.Context, username string) error {
	now := time.Now().Format(time.RFC3339)
	pipe := r.redis.Pipeline()
	pipe.SAdd(ctx, onlineUsersKey, username)
	pipe.Set(ctx, lastSeenKeyPrefix+username, now, 0)
	if _, err := pipe.Exec(ctx); err != nil {
		return err
	}
	return r.publishPresence(ctx, username, true, now)
}

func (r *PresenceRedisRepository) SetOffline(ctx context.Context, username string) error {
	now := time.Now().Format(time.RFC3339)
	pipe := r.redis.Pipeline()
	pipe.SRem(ctx, onlineUsersKey, username)
	pipe.Set(ctx, lastSeenKeyPrefix+username, now, 0)
	if _, err := pipe.Exec(ctx); err != nil {
		return err
	}
	return r.publishPresence(ctx, username, false, now)
}

func (r *PresenceRedisRepository) publishPresence(ctx context.Context, username string, online bool, lastActiveAt string) error {
	evt := domain.PresenceEvent{
		Username:     username,
		Online:       online,
		LastActiveAt: lastActiveAt,
	}
	raw, err := json.Marshal(evt)
	if err != nil {
		return err
	}
	return r.redis.Publish(ctx, r.presenceChannel, string(raw)).Err()
}
