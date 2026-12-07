package ws

import (
	"context"
	"log/slog"
	"net/http"
	"strings"
	"sync"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/auth"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/gorilla/websocket"
)

type Upgrader struct {
	upgrader     websocket.Upgrader
	verifier     *auth.JWTVerifier
	blacklist    domain.TokenBlacklistReader
	hub          *Hub
	handler      *Handler
	presence     domain.PresenceStore
	presenceMu   [defaultShardCount]sync.Mutex
	pingInterval time.Duration
	pongWait     time.Duration
	log          *slog.Logger
}

func NewUpgrader(
	allowedOrigins []string,
	verifier *auth.JWTVerifier,
	blacklist domain.TokenBlacklistReader,
	hub *Hub,
	handler *Handler,
	presence domain.PresenceStore,
	pingInterval time.Duration,
	pongWait time.Duration,
	log *slog.Logger,
) *Upgrader {
	u := &Upgrader{
		verifier:     verifier,
		blacklist:    blacklist,
		hub:          hub,
		handler:      handler,
		presence:     presence,
		pingInterval: pingInterval,
		pongWait:     pongWait,
		log:          log,
	}
	u.upgrader = websocket.Upgrader{
		ReadBufferSize:  4096,
		WriteBufferSize: 4096,
		CheckOrigin: func(r *http.Request) bool {
			return isOriginAllowed(r.Header.Get("Origin"), allowedOrigins)
		},
	}
	return u
}

func (u *Upgrader) ServeHTTP(w http.ResponseWriter, r *http.Request) {
	token := extractToken(r)
	claims, err := u.verifier.Verify(token)
	if err != nil {
		http.Error(w, "Unauthorized: "+err.Error(), http.StatusUnauthorized)
		return
	}

	if u.isTokenRevoked(r.Context(), claims) {
		http.Error(w, "Unauthorized: token has been revoked", http.StatusUnauthorized)
		return
	}

	conn, err := u.upgrader.Upgrade(w, r, nil)
	if err != nil {
		u.log.Warn("websocket upgrade failed", "error", err)
		return
	}

	client := NewClient(
		claims.UserID,
		claims.Subject,
		claims.Role,
		conn,
		u.handler,
		u.pingInterval,
		u.pongWait,
		u.log,
		u.handleDisconnect,
		u.handlePong,
	)

	u.registerClient(client)

	u.hub.TrackPump(2)
	go func() {
		defer u.hub.DonePump()
		client.WritePump()
	}()
	go func() {
		defer u.hub.DonePump()
		client.ReadPump()
	}()
}

func (u *Upgrader) registerClient(client *Client) {
	becameOnline := u.hub.Register(client)
	if !becameOnline || u.presence == nil {
		return
	}

	mu := &u.presenceMu[shardIndex(client.Username)]
	mu.Lock()
	defer mu.Unlock()

	if u.hub.IsUserOnline(client.Username) {
		ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
		_ = u.presence.SetOnline(ctx, client.Username)
		cancel()
	}
}

func (u *Upgrader) handleDisconnect(client *Client) {
	becameOffline := u.hub.Unregister(client)
	if !becameOffline || u.presence == nil {
		return
	}

	mu := &u.presenceMu[shardIndex(client.Username)]
	mu.Lock()
	defer mu.Unlock()

	if !u.hub.IsUserOnline(client.Username) {
		ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
		_ = u.presence.SetOffline(ctx, client.Username)
		cancel()
	}
}

func (u *Upgrader) handlePong(client *Client) {
	if u.presence == nil {
		return
	}
	ctx, cancel := context.WithTimeout(context.Background(), time.Second)
	_ = u.presence.TouchPresence(ctx, client.Username)
	cancel()
}

func (u *Upgrader) isTokenRevoked(ctx context.Context, claims *auth.Claims) bool {
	if u.blacklist == nil {
		return false
	}
	var issuedAt time.Time
	if claims.IssuedAt != nil {
		issuedAt = claims.IssuedAt.Time
	}
	checkCtx, cancelCheck := context.WithTimeout(ctx, 2*time.Second)
	defer cancelCheck()

	revoked, checkErr := u.blacklist.IsTokenRevoked(checkCtx, claims.UserID, claims.Subject, issuedAt)
	if checkErr != nil {
		u.log.Warn("failed to check token blacklist, skipping", "username", claims.Subject, "error", checkErr)
		return false
	}
	return revoked
}

func extractToken(r *http.Request) string {
	if token := r.Header.Get("Authorization"); strings.TrimSpace(token) != "" {
		return token
	}
	return r.URL.Query().Get("token")
}

func isOriginAllowed(origin string, allowed []string) bool {
	if origin == "" {
		return true
	}
	for _, pattern := range allowed {
		if pattern == "*" || strings.EqualFold(pattern, origin) {
			return true
		}
		if strings.HasPrefix(pattern, "https://*.") {
			suffix := strings.TrimPrefix(pattern, "https://*")
			if strings.HasPrefix(origin, "https://") && strings.HasSuffix(origin, suffix) {
				return true
			}
		}
	}
	return false
}
