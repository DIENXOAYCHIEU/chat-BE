package repository

import (
	"context"
	"encoding/json"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/redis/go-redis/v9"
)

const (
	onlineUsersKey       = "presence:online"
	lastSeenKeyPrefix    = "presence:last_seen:"
	localDateTimeLayout  = "2006-01-02T15:04:05.999999999"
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
	now := time.Now().Format(localDateTimeLayout)
	if err := r.writePresenceState(ctx, username, true, now); err != nil {
		return err
	}
	return r.publishPresence(ctx, username, true, now)
}

func (r *PresenceRedisRepository) TouchPresence(ctx context.Context, username string) error {
	now := time.Now().Format(localDateTimeLayout)
	return r.writePresenceState(ctx, username, true, now)
}

func (r *PresenceRedisRepository) SetOffline(ctx context.Context, username string) error {
	now := time.Now().Format(localDateTimeLayout)
	if err := r.writePresenceState(ctx, username, false, now); err != nil {
		return err
	}
	return r.publishPresence(ctx, username, false, now)
}

func (r *PresenceRedisRepository) writePresenceState(ctx context.Context, username string, online bool, lastSeen string) error {
	pipe := r.redis.Pipeline()
	if online {
		pipe.SAdd(ctx, onlineUsersKey, username)
	} else {
		pipe.SRem(ctx, onlineUsersKey, username)
	}
	pipe.Set(ctx, lastSeenKeyPrefix+username, lastSeen, 0)
	_, err := pipe.Exec(ctx)
	return err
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
