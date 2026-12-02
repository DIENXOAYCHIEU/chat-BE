package domain

import "context"

// EventPublisher đẩy sự kiện từ client vào message broker (Redis Stream)
type EventPublisher interface {
	PublishInbound(ctx context.Context, event InboundClientEvent) error
}

// PresenceStore lưu và đồng bộ trạng thái Online/Offline trên Redis
type PresenceStore interface {
	SetOnline(ctx context.Context, username string) error
	SetOffline(ctx context.Context, username string) error
}

// RoomMembershipReader đọc danh sách thành viên phòng (cache từ Spring Boot)
type RoomMembershipReader interface {
	GetRoomMembers(ctx context.Context, roomID int64) ([]string, error)
	IsMember(ctx context.Context, roomID int64, username string) (bool, error)
}
