package server

import (
	"context"
	"log/slog"
	"net/http"
	"os"
	"os/signal"
	"sync"
	"syscall"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/ws"
	"github.com/redis/go-redis/v9"
)

// WaitForShutdown dừng HTTP server, worker Redis và đóng toàn bộ WebSocket an toàn trước khi đóng Redis client
func WaitForShutdown(
	srv *http.Server,
	serverErr <-chan error,
	cancelWorkers context.CancelFunc,
	workerWG *sync.WaitGroup,
	hub *ws.Hub,
	redisClient *redis.Client,
	shutdownTimeout time.Duration,
	log *slog.Logger,
) {
	if shutdownTimeout <= 0 {
		shutdownTimeout = 10 * time.Second
	}

	stop := make(chan os.Signal, 1)
	signal.Notify(stop, syscall.SIGINT, syscall.SIGTERM)
	defer signal.Stop(stop)

	select {
	case sig := <-stop:
		log.Info("shutdown signal received", "signal", sig.String())
	case err := <-serverErr:
		log.Error("http server stopped unexpectedly", "error", err)
	}

	ctx, cancel := context.WithTimeout(context.Background(), shutdownTimeout)
	defer cancel()

	// 1. Ngừng nhận HTTP / WebSocket upgrade mới
	if err := srv.Shutdown(ctx); err != nil {
		log.Error("http server shutdown error", "error", err)
	}

	// 2. Dừng Redis subscriber trước khi ngắt kết nối client
	cancelWorkers()
	if workerWG != nil {
		waitGroupWithContext(ctx, workerWG)
	}

	// 3. Đóng êm các WebSocket hiện có và chờ Read/Write pump chạy xong SetOffline lên Redis
	hub.Shutdown(ctx)

	// 4. Đóng Redis client sau cùng khi mọi tác vụ presence đã hoàn tất
	if err := redisClient.Close(); err != nil {
		log.Error("redis client close error", "error", err)
	}

	log.Info("realtime-gateway stopped gracefully")
}

func waitGroupWithContext(ctx context.Context, wg *sync.WaitGroup) {
	done := make(chan struct{})
	go func() {
		wg.Wait()
		close(done)
	}()

	select {
	case <-done:
	case <-ctx.Done():
	}
}
