package ws

import (
	"context"
	"encoding/json"
	"log/slog"
	"net/http"
	"strings"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/auth"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/service"
	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
	"github.com/gorilla/websocket"
)

type Upgrader struct {
	upgrader     websocket.Upgrader
	verifier     *auth.JWTVerifier
	blacklist    domain.TokenBlacklistReader
	hub          *Hub
	handler      *Handler
	presence     *service.PresenceService
	rateLimiter  *RateLimiter
	metrics      *metrics.Metrics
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
	presence *service.PresenceService,
	rateLimiter *RateLimiter,
	m *metrics.Metrics,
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
		rateLimiter:  rateLimiter,
		metrics:      m,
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

	maxTabs := 0
	if u.rateLimiter != nil {
		maxTabs = u.rateLimiter.MaxTabsPerUser()
	}
	if maxTabs > 0 && u.hub.UserConnectionCount(claims.Subject) >= maxTabs {
		u.metrics.ObserveDropped("tab_limit_exceeded")
		http.Error(w, "Too Many Requests: active connection limit exceeded", http.StatusTooManyRequests)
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

	registered, becameOnline := u.hub.RegisterWithLimit(client, maxTabs)
	if !registered {
		u.metrics.ObserveDropped("tab_limit_exceeded")
		_ = conn.WriteMessage(websocket.TextMessage, buildErrorPayload("active connection limit exceeded"))
		_ = conn.Close()
		return
	}

	if u.presence != nil {
		u.presence.OnConnect(client.Username, becameOnline)
	}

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

func (u *Upgrader) handleDisconnect(client *Client) {
	becameOffline := u.hub.Unregister(client)
	if becameOffline && u.rateLimiter != nil {
		u.rateLimiter.Remove(client.Username)
	}
	if u.presence != nil {
		u.presence.OnDisconnect(client.Username, becameOffline)
	}
}

func (u *Upgrader) handlePong(client *Client) {
	if u.presence == nil {
		return
	}
	ctx, cancel := context.WithTimeout(context.Background(), time.Second)
	u.presence.Heartbeat(ctx, client.Username)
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

func buildErrorPayload(message string) []byte {
	dataBytes, _ := json.Marshal(domain.ErrorPayload{Message: message})
	raw, _ := json.Marshal(domain.WebSocketPayload{
		Version:   domain.EventContractVersion,
		Event:     string(domain.OutboundEventError),
		Data:      dataBytes,
		Timestamp: time.Now().Format(time.RFC3339),
	})
	return raw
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
