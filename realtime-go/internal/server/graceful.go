package server

import (
	"context"
	"log/slog"
	"net/http"
	"os"
	"os/signal"
	"syscall"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/ws"
	"github.com/redis/go-redis/v9"
)

func WaitForShutdown(
	srv *http.Server,
	cancelWorkers context.CancelFunc,
	hub *ws.Hub,
	redisClient *redis.Client,
	log *slog.Logger,
) {
	stop := make(chan os.Signal, 1)
	signal.Notify(stop, syscall.SIGINT, syscall.SIGTERM)

	sig := <-stop
	log.Info("shutdown signal received", "signal", sig.String())

	cancelWorkers()

	ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
	defer cancel()

	hub.CloseAll()

	if err := srv.Shutdown(ctx); err != nil {
		log.Error("http server shutdown error", "error", err)
	}

	if err := redisClient.Close(); err != nil {
		log.Error("redis client close error", "error", err)
	}

	log.Info("realtime-gateway stopped gracefully")
}
