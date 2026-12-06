package repository

import (
	"context"
	"errors"
	"fmt"
	"strconv"
	"strings"
	"time"

	"github.com/redis/go-redis/v9"
)

const (
	accessBlacklistUserPrefix     = "auth:blacklist:user:"
	accessBlacklistUsernamePrefix = "auth:blacklist:username:"
)

// TokenBlacklistRedisRepository đọc danh sách thu hồi Access Token do core-spring ghi lên Redis
type TokenBlacklistRedisRepository struct {
	redis *redis.Client
}

func NewTokenBlacklistRedisRepository(redis *redis.Client) *TokenBlacklistRedisRepository {
	return &TokenBlacklistRedisRepository{redis: redis}
}

func (r *TokenBlacklistRedisRepository) IsTokenRevoked(
	ctx context.Context,
	userID int64,
	username string,
	issuedAt time.Time,
) (bool, error) {
	var keys []string
	if userID > 0 {
		keys = append(keys, fmt.Sprintf("%s%d", accessBlacklistUserPrefix, userID))
	}
	if trimmed := strings.TrimSpace(username); trimmed != "" {
		keys = append(keys, accessBlacklistUsernamePrefix+trimmed)
	}

	for _, key := range keys {
		raw, err := r.redis.Get(ctx, key).Result()
		if errors.Is(err, redis.Nil) {
			continue
		}
		if err != nil {
			return false, err
		}

		revokedAtMillis, parseErr := strconv.ParseInt(strings.TrimSpace(raw), 10, 64)
		if parseErr != nil {
			continue
		}
		if issuedAt.IsZero() || issuedAt.UnixMilli() <= revokedAtMillis {
			return true, nil
		}
	}

	return false, nil
}
