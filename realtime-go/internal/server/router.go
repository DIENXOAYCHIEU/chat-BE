package server

import (
	"context"
	"encoding/json"
	"net/http"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/broker"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/ws"
	"github.com/redis/go-redis/v9"
)

func NewRouter(upgrader *ws.Upgrader, redisClient *redis.Client) http.Handler {
	mux := http.NewServeMux()

	mux.Handle("/ws", upgrader)

	mux.HandleFunc("GET /healthz", func(w http.ResponseWriter, r *http.Request) {
		writeJSON(w, http.StatusOK, map[string]string{"status": "ok"})
	})

	mux.HandleFunc("GET /readyz", func(w http.ResponseWriter, r *http.Request) {
		ctx, cancel := context.WithTimeout(r.Context(), 2*time.Second)
		defer cancel()

		if err := broker.PingRedis(ctx, redisClient); err != nil {
			writeJSON(w, http.StatusServiceUnavailable, map[string]string{
				"status": "not_ready",
				"error":  err.Error(),
			})
			return
		}
		writeJSON(w, http.StatusOK, map[string]string{"status": "ready"})
	})

	return mux
}

func writeJSON(w http.ResponseWriter, status int, body any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(status)
	_ = json.NewEncoder(w).Encode(body)
}
