package ws

import (
	"context"
	"log/slog"
	"net/http"
	"strings"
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
	pingInterval time.Duration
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
	log *slog.Logger,
) *Upgrader {
	u := &Upgrader{
		verifier:     verifier,
		blacklist:    blacklist,
		hub:          hub,
		handler:      handler,
		presence:     presence,
		pingInterval: pingInterval,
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
	token := r.Header.Get("Authorization")
	if strings.TrimSpace(token) == "" {
		token = r.URL.Query().Get("token")
	}

	claims, err := u.verifier.Verify(token)
	if err != nil {
		http.Error(w, "Unauthorized: "+err.Error(), http.StatusUnauthorized)
		return
	}

	if u.blacklist != nil {
		var issuedAt time.Time
		if claims.IssuedAt != nil {
			issuedAt = claims.IssuedAt.Time
		}
		checkCtx, cancelCheck := context.WithTimeout(r.Context(), 2*time.Second)
		revoked, checkErr := u.blacklist.IsTokenRevoked(checkCtx, claims.UserID, claims.Subject, issuedAt)
		cancelCheck()
		if checkErr != nil {
			u.log.Warn("failed to check token blacklist, skipping", "username", claims.Subject, "error", checkErr)
		} else if revoked {
			http.Error(w, "Unauthorized: token has been revoked", http.StatusUnauthorized)
			return
		}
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
		u.hub,
		u.handler,
		u.pingInterval,
		u.log,
		func(c *Client) {
			if becameOffline := u.hub.Unregister(c); becameOffline {
				ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
				defer cancel()
				_ = u.presence.SetOffline(ctx, c.Username)
			}
		},
	)

	if becameOnline := u.hub.Register(client); becameOnline {
		ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
		_ = u.presence.SetOnline(ctx, client.Username)
		cancel()
	}

	go client.WritePump()
	go client.ReadPump()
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
