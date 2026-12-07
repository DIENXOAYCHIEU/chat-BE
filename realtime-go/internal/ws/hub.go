package ws

import (
	"context"
	"hash/fnv"
	"sync"

	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
)

const defaultShardCount = 32

type userShard struct {
	mu    sync.RWMutex
	users map[string]map[*Client]bool
}

// Hub quản lý kết nối WebSocket theo Sharded Map (username -> map[*Client]bool) và Room subscriptions.
type Hub struct {
	shards    [defaultShardCount]*userShard
	roomMu    sync.RWMutex
	roomUsers map[int64]map[string]bool
	userRooms map[string]map[int64]bool
	clientWG  sync.WaitGroup
	metrics   *metrics.Metrics
}

func NewHub() *Hub {
	return NewHubWithMetrics(nil)
}

func NewHubWithMetrics(m *metrics.Metrics) *Hub {
	h := &Hub{
		roomUsers: make(map[int64]map[string]bool),
		userRooms: make(map[string]map[int64]bool),
		metrics:   m,
	}
	for i := range h.shards {
		h.shards[i] = &userShard{
			users: make(map[string]map[*Client]bool),
		}
	}
	return h
}

func (h *Hub) shardFor(username string) *userShard {
	return h.shards[shardIndex(username)]
}

func shardIndex(username string) uint32 {
	hasher := fnv.New32a()
	_, _ = hasher.Write([]byte(username))
	return hasher.Sum32() % defaultShardCount
}

// TrackPump đánh dấu vòng đời goroutine bơm Read/Write để Graceful Shutdown chờ thoát sạch.
func (h *Hub) TrackPump(count int) {
	h.clientWG.Add(count)
}

// DonePump đánh dấu một goroutine bơm Read/Write đã kết thúc.
func (h *Hub) DonePump() {
	h.clientWG.Done()
}

// Register đăng ký client và trả về true nếu đây là kết nối online đầu tiên của user.
func (h *Hub) Register(client *Client) bool {
	_, becameOnline := h.RegisterWithLimit(client, 0)
	return becameOnline
}

// RegisterWithLimit đăng ký client nếu số tab của user chưa vượt quá maxConnections (0 = không giới hạn).
func (h *Hub) RegisterWithLimit(client *Client, maxConnections int) (registered bool, becameOnline bool) {
	shard := h.shardFor(client.Username)
	shard.mu.Lock()
	defer shard.mu.Unlock()

	conns, exists := shard.users[client.Username]
	if !exists {
		conns = make(map[*Client]bool)
		shard.users[client.Username] = conns
	}
	if maxConnections > 0 && len(conns) >= maxConnections {
		if len(conns) == 0 {
			delete(shard.users, client.Username)
		}
		return false, false
	}

	if !conns[client] {
		conns[client] = true
		h.metrics.IncActiveConnections()
	}
	return true, len(conns) == 1
}

// Unregister gỡ bỏ client và trả về true nếu user không còn kết nối nào (offline hoàn toàn).
func (h *Hub) Unregister(client *Client) bool {
	shard := h.shardFor(client.Username)
	shard.mu.Lock()
	conns, exists := shard.users[client.Username]
	if !exists || !conns[client] {
		shard.mu.Unlock()
		return false
	}
	delete(conns, client)
	h.metrics.DecActiveConnections()
	becameOffline := len(conns) == 0
	if becameOffline {
		delete(shard.users, client.Username)
	}
	shard.mu.Unlock()

	if becameOffline {
		h.unsubscribeAllRooms(client.Username)
	}
	return becameOffline
}

func (h *Hub) IsUserOnline(username string) bool {
	shard := h.shardFor(username)
	shard.mu.RLock()
	defer shard.mu.RUnlock()

	return len(shard.users[username]) > 0
}

// UserConnectionCount trả về số kết nối (tab) hiện tại của một user.
func (h *Hub) UserConnectionCount(username string) int {
	shard := h.shardFor(username)
	shard.mu.RLock()
	defer shard.mu.RUnlock()

	return len(shard.users[username])
}

func (h *Hub) ConnectionCount() int {
	total := 0
	for _, shard := range h.shards {
		shard.mu.RLock()
		for _, conns := range shard.users {
			total += len(conns)
		}
		shard.mu.RUnlock()
	}
	return total
}

// DisconnectUser gửi thông điệp cuối (như FORCE_DISCONNECT) và đóng toàn bộ socket đang mở của user.
func (h *Hub) DisconnectUser(username string, finalPayload []byte) {
	targets := h.snapshotUserClients(username)
	for _, client := range targets {
		client.CloseGracefully(finalPayload)
	}
}

func (h *Hub) SubscribeRoom(username string, roomID int64) {
	h.roomMu.Lock()
	defer h.roomMu.Unlock()

	members, exists := h.roomUsers[roomID]
	if !exists {
		members = make(map[string]bool)
		h.roomUsers[roomID] = members
	}
	members[username] = true

	rooms, rExists := h.userRooms[username]
	if !rExists {
		rooms = make(map[int64]bool)
		h.userRooms[username] = rooms
	}
	rooms[roomID] = true
}

func (h *Hub) UnsubscribeRoom(username string, roomID int64) {
	h.roomMu.Lock()
	defer h.roomMu.Unlock()

	h.removeRoomSubscriptionLocked(username, roomID)
}

func (h *Hub) unsubscribeAllRooms(username string) {
	h.roomMu.Lock()
	defer h.roomMu.Unlock()

	rooms, exists := h.userRooms[username]
	if !exists {
		return
	}
	for roomID := range rooms {
		if members, ok := h.roomUsers[roomID]; ok {
			delete(members, username)
			if len(members) == 0 {
				delete(h.roomUsers, roomID)
			}
		}
	}
	delete(h.userRooms, username)
}

func (h *Hub) removeRoomSubscriptionLocked(username string, roomID int64) {
	if members, exists := h.roomUsers[roomID]; exists {
		delete(members, username)
		if len(members) == 0 {
			delete(h.roomUsers, roomID)
		}
	}
	if rooms, exists := h.userRooms[username]; exists {
		delete(rooms, roomID)
		if len(rooms) == 0 {
			delete(h.userRooms, username)
		}
	}
}

func (h *Hub) SendToUsers(usernames []string, payload []byte) {
	for _, username := range usernames {
		shard := h.shardFor(username)
		shard.mu.RLock()
		conns := shard.users[username]
		for client := range conns {
			client.Enqueue(payload)
		}
		shard.mu.RUnlock()
	}
}

func (h *Hub) BroadcastToRoom(roomID int64, payload []byte) {
	h.roomMu.RLock()
	members := h.roomUsers[roomID]
	usernames := make([]string, 0, len(members))
	for username := range members {
		usernames = append(usernames, username)
	}
	h.roomMu.RUnlock()

	h.SendToUsers(usernames, payload)
}

func (h *Hub) BroadcastAll(payload []byte) {
	for _, shard := range h.shards {
		shard.mu.RLock()
		for _, conns := range shard.users {
			for client := range conns {
				client.Enqueue(payload)
			}
		}
		shard.mu.RUnlock()
	}
}

// Shutdown đóng êm toàn bộ kết nối WebSocket và chờ các Read/Write pump chạy xong onDisconnect trước khi tắt Redis.
func (h *Hub) Shutdown(ctx context.Context) {
	targets := h.snapshotAllClients()
	for _, client := range targets {
		client.CloseGracefully(nil)
	}

	done := make(chan struct{})
	go func() {
		h.clientWG.Wait()
		close(done)
	}()

	select {
	case <-done:
		return
	case <-ctx.Done():
		for _, client := range h.snapshotAllClients() {
			client.Close()
		}
		<-done
	}
}

func (h *Hub) snapshotUserClients(username string) []*Client {
	shard := h.shardFor(username)
	shard.mu.RLock()
	defer shard.mu.RUnlock()

	conns := shard.users[username]
	targets := make([]*Client, 0, len(conns))
	for client := range conns {
		targets = append(targets, client)
	}
	return targets
}

func (h *Hub) snapshotAllClients() []*Client {
	var targets []*Client
	for _, shard := range h.shards {
		shard.mu.RLock()
		for _, conns := range shard.users {
			for client := range conns {
				targets = append(targets, client)
			}
		}
		shard.mu.RUnlock()
	}
	return targets
}
