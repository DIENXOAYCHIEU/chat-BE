package repository

import (
	"context"
	"fmt"

	"github.com/redis/go-redis/v9"
)

const roomMembersKeyPrefix = "room:members:"

type RoomCacheRedisRepository struct {
	redis *redis.Client
}

func NewRoomCacheRedisRepository(redis *redis.Client) *RoomCacheRedisRepository {
	return &RoomCacheRedisRepository{redis: redis}
}

func (r *RoomCacheRedisRepository) GetRoomMembers(ctx context.Context, roomID int64) ([]string, error) {
	key := fmt.Sprintf("%s%d", roomMembersKeyPrefix, roomID)
	return r.redis.SMembers(ctx, key).Result()
}

func (r *RoomCacheRedisRepository) IsMember(ctx context.Context, roomID int64, username string) (bool, error) {
	key := fmt.Sprintf("%s%d", roomMembersKeyPrefix, roomID)
	return r.redis.SIsMember(ctx, key, username).Result()
}
