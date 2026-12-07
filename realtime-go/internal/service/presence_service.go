package service

import (
	"context"
	"hash/fnv"
	"log/slog"
	"sync"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
)

const presenceShardCount = 32

// PresenceService điều phối trạng thái Online/Offline trên Redis đồng bộ theo Hub kết nối.
type PresenceService struct {
	hub      domain.UserPresenceReader
	store    domain.PresenceStore
	shardsMu [presenceShardCount]sync.Mutex
	log      *slog.Logger
}

func NewPresenceService(
	hub domain.UserPresenceReader,
	store domain.PresenceStore,
	log *slog.Logger,
) *PresenceService {
	return &PresenceService{
		hub:   hub,
		store: store,
		log:   log,
	}
}

// OnConnect cập nhật trạng thái online lên Redis khi user mở kết nối WebSocket đầu tiên.
func (s *PresenceService) OnConnect(username string, becameOnline bool) {
	if !becameOnline || s.store == nil {
		return
	}

	mu := s.lockFor(username)
	mu.Lock()
	defer mu.Unlock()

	if s.hub != nil && !s.hub.IsUserOnline(username) {
		return
	}

	ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
	defer cancel()
	if err := s.store.SetOnline(ctx, username); err != nil && s.log != nil {
		s.log.Warn("failed to set user online", "username", username, "error", err)
	}
}

// OnDisconnect cập nhật trạng thái offline lên Redis khi user đóng kết nối WebSocket cuối cùng.
func (s *PresenceService) OnDisconnect(username string, becameOffline bool) {
	if !becameOffline || s.store == nil {
		return
	}

	mu := s.lockFor(username)
	mu.Lock()
	defer mu.Unlock()

	if s.hub != nil && s.hub.IsUserOnline(username) {
		return
	}

	ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
	defer cancel()
	if err := s.store.SetOffline(ctx, username); err != nil && s.log != nil {
		s.log.Warn("failed to set user offline", "username", username, "error", err)
	}
}

// Heartbeat làm mới TTL/last_seen khi nhận PING hoặc PONG từ client.
func (s *PresenceService) Heartbeat(ctx context.Context, username string) {
	if s.store == nil {
		return
	}
	if err := s.store.TouchPresence(ctx, username); err != nil && s.log != nil {
		s.log.Debug("failed to touch presence", "username", username, "error", err)
	}
}

func (s *PresenceService) lockFor(username string) *sync.Mutex {
	hasher := fnv.New32a()
	_, _ = hasher.Write([]byte(username))
	return &s.shardsMu[hasher.Sum32()%presenceShardCount]
}
