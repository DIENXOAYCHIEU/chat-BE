package ws

import (
	"hash/fnv"
	"sync"
)

const defaultShardCount = 32

type userShard struct {
	mu    sync.RWMutex
	users map[string]map[*Client]struct{}
}

// Hub quản lý kết nối WebSocket theo Sharded Map (username -> connections) và Room subscriptions
type Hub struct {
	shards    [defaultShardCount]*userShard
	roomMu    sync.RWMutex
	roomUsers map[int64]map[string]struct{}
}

func NewHub() *Hub {
	h := &Hub{
		roomUsers: make(map[int64]map[string]struct{}),
	}
	for i := range h.shards {
		h.shards[i] = &userShard{
			users: make(map[string]map[*Client]struct{}),
		}
	}
	return h
}

func (h *Hub) shardFor(username string) *userShard {
	hasher := fnv.New32a()
	_, _ = hasher.Write([]byte(username))
	return h.shards[hasher.Sum32()%defaultShardCount]
}

// Register đăng ký client và trả về true nếu đây là kết nối online đầu tiên của user
func (h *Hub) Register(client *Client) bool {
	shard := h.shardFor(client.Username)
	shard.mu.Lock()
	defer shard.mu.Unlock()

	conns, exists := shard.users[client.Username]
	if !exists {
		conns = make(map[*Client]struct{})
		shard.users[client.Username] = conns
	}
	conns[client] = struct{}{}
	return len(conns) == 1
}

// Unregister gỡ bỏ client và trả về true nếu user không còn kết nối nào (offline)
func (h *Hub) Unregister(client *Client) bool {
	shard := h.shardFor(client.Username)
	shard.mu.Lock()
	defer shard.mu.Unlock()

	conns, exists := shard.users[client.Username]
	if !exists {
		return false
	}
	delete(conns, client)
	if len(conns) == 0 {
		delete(shard.users, client.Username)
		return true
	}
	return false
}

// DisconnectUser gửi thông điệp cuối (như FORCE_DISCONNECT) và đóng toàn bộ socket đang mở của user
func (h *Hub) DisconnectUser(username string, finalPayload []byte) {
	shard := h.shardFor(username)
	shard.mu.RLock()
	conns := shard.users[username]
	targets := make([]*Client, 0, len(conns))
	for client := range conns {
		targets = append(targets, client)
	}
	shard.mu.RUnlock()

	for _, client := range targets {
		client.CloseGracefully(finalPayload)
	}
}

func (h *Hub) SubscribeRoom(username string, roomID int64) {
	h.roomMu.Lock()
	defer h.roomMu.Unlock()

	members, exists := h.roomUsers[roomID]
	if !exists {
		members = make(map[string]struct{})
		h.roomUsers[roomID] = members
	}
	members[username] = struct{}{}
}

func (h *Hub) UnsubscribeRoom(username string, roomID int64) {
	h.roomMu.Lock()
	defer h.roomMu.Unlock()

	members, exists := h.roomUsers[roomID]
	if !exists {
		return
	}
	delete(members, username)
	if len(members) == 0 {
		delete(h.roomUsers, roomID)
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

func (h *Hub) CloseAll() {
	for _, shard := range h.shards {
		shard.mu.Lock()
		for username, conns := range shard.users {
			for client := range conns {
				client.Close()
			}
			delete(shard.users, username)
		}
		shard.mu.Unlock()
	}
}
