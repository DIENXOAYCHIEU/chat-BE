package ws

import (
	"sync"
	"time"
)

const (
	defaultMaxTabsPerUser    = 5
	defaultMsgBurst          = 10
	defaultMsgRatePerSecond  = 5.0
	defaultTypingBurst       = 6
	defaultTypingRatePerSec  = 2.0
)

// RateLimitConfig cấu hình chống spam tin nhắn/typing và giới hạn số kết nối (tab) trên mỗi user.
type RateLimitConfig struct {
	MaxTabsPerUser      int
	MessageBurst        float64
	MessageRatePerSec   float64
	TypingBurst         float64
	TypingRatePerSec    float64
}

func DefaultRateLimitConfig() RateLimitConfig {
	return RateLimitConfig{
		MaxTabsPerUser:    defaultMaxTabsPerUser,
		MessageBurst:      defaultMsgBurst,
		MessageRatePerSec: defaultMsgRatePerSecond,
		TypingBurst:       defaultTypingBurst,
		TypingRatePerSec:  defaultTypingRatePerSec,
	}
}

type tokenBucket struct {
	tokens     float64
	lastRefill time.Time
}

func (b *tokenBucket) allow(now time.Time, burst, rate float64) bool {
	if b.lastRefill.IsZero() {
		b.tokens = burst
		b.lastRefill = now
	} else {
		elapsed := now.Sub(b.lastRefill).Seconds()
		if elapsed > 0 {
			b.tokens += elapsed * rate
			if b.tokens > burst {
				b.tokens = burst
			}
			b.lastRefill = now
		}
	}

	if b.tokens < 1.0 {
		return false
	}
	b.tokens -= 1.0
	return true
}

type userBuckets struct {
	message tokenBucket
	typing  tokenBucket
}

// RateLimiter áp dụng Token Bucket cho MESSAGE và TYPING theo từng user (an toàn concurrency).
type RateLimiter struct {
	cfg     RateLimitConfig
	shards  [defaultShardCount]*rateShard
}

type rateShard struct {
	mu    sync.Mutex
	users map[string]*userBuckets
}

func NewRateLimiter(cfg RateLimitConfig) *RateLimiter {
	if cfg.MaxTabsPerUser <= 0 {
		cfg.MaxTabsPerUser = defaultMaxTabsPerUser
	}
	if cfg.MessageBurst <= 0 {
		cfg.MessageBurst = defaultMsgBurst
	}
	if cfg.MessageRatePerSec <= 0 {
		cfg.MessageRatePerSec = defaultMsgRatePerSecond
	}
	if cfg.TypingBurst <= 0 {
		cfg.TypingBurst = defaultTypingBurst
	}
	if cfg.TypingRatePerSec <= 0 {
		cfg.TypingRatePerSec = defaultTypingRatePerSec
	}

	rl := &RateLimiter{cfg: cfg}
	for i := range rl.shards {
		rl.shards[i] = &rateShard{
			users: make(map[string]*userBuckets),
		}
	}
	return rl
}

// MaxTabsPerUser trả về số tab WebSocket tối đa cho phép trên mỗi user.
func (r *RateLimiter) MaxTabsPerUser() int {
	return r.cfg.MaxTabsPerUser
}

// AllowMessage kiểm tra user có được phép gửi frame MESSAGE tại thời điểm hiện tại hay không.
func (r *RateLimiter) AllowMessage(username string) bool {
	return r.allow(username, true, time.Now())
}

// AllowTyping kiểm tra user có được phép gửi frame TYPING/TYPING_START/TYPING_STOP hay không.
func (r *RateLimiter) AllowTyping(username string) bool {
	return r.allow(username, false, time.Now())
}

// Remove dọn dẹp state rate-limit khi user đã đóng toàn bộ kết nối WebSocket.
func (r *RateLimiter) Remove(username string) {
	shard := r.shards[shardIndex(username)]
	shard.mu.Lock()
	delete(shard.users, username)
	shard.mu.Unlock()
}

func (r *RateLimiter) allow(username string, isMessage bool, now time.Time) bool {
	shard := r.shards[shardIndex(username)]
	shard.mu.Lock()
	defer shard.mu.Unlock()

	buckets, exists := shard.users[username]
	if !exists {
		buckets = &userBuckets{}
		shard.users[username] = buckets
	}

	if isMessage {
		return buckets.message.allow(now, r.cfg.MessageBurst, r.cfg.MessageRatePerSec)
	}
	return buckets.typing.allow(now, r.cfg.TypingBurst, r.cfg.TypingRatePerSec)
}
