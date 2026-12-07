package domain

import (
	"context"
	"time"
)

// EventPublisher đẩy sự kiện từ client vào message broker (Redis Stream chat:inbound).
type EventPublisher interface {
	PublishInbound(ctx context.Context, event InboundClientEvent) error
}

// PresenceStore lưu và đồng bộ trạng thái Online/Offline trên Redis (presence:online, presence:last_seen:*).
type PresenceStore interface {
	SetOnline(ctx context.Context, username string) error
	TouchPresence(ctx context.Context, username string) error
	SetOffline(ctx context.Context, username string) error
}

// RoomMembershipReader đọc danh sách thành viên phòng (cache từ Spring Boot trên room:members:*).
type RoomMembershipReader interface {
	GetRoomMembers(ctx context.Context, roomID int64) ([]string, error)
	IsMember(ctx context.Context, roomID int64, username string) (bool, error)
}

// TokenBlacklistReader kiểm tra Access Token đã bị thu hồi trên Redis hay chưa (auth:blacklist:*).
type TokenBlacklistReader interface {
	IsTokenRevoked(ctx context.Context, userID int64, username string, issuedAt time.Time) (bool, error)
}

// RoomSubscriptionManager quản lý việc đăng ký/hủy đăng ký nhận sự kiện phòng trên Hub.
type RoomSubscriptionManager interface {
	SubscribeRoom(username string, roomID int64)
	UnsubscribeRoom(username string, roomID int64)
}

// UserPresenceReader kiểm tra trạng thái online hiện tại của user trên Hub.
type UserPresenceReader interface {
	IsUserOnline(username string) bool
}
