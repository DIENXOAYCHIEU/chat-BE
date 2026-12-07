package main

import (
	"context"
	"errors"
	"net/http"
	"sync"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/auth"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/broker"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/config"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/repository"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/server"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/ws"
	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/logger"
)

func main() {
	cfg := config.Load()
	log := logger.New(cfg.LogLevel)

	redisClient := broker.NewRedisClient(cfg.RedisAddr, cfg.RedisPassword)
	presenceRepo := repository.NewPresenceRedisRepository(redisClient, cfg.PresenceChannel)
	roomCacheRepo := repository.NewRoomCacheRedisRepository(redisClient)
	tokenBlacklistRepo := repository.NewTokenBlacklistRedisRepository(redisClient)

	inboundPub := broker.NewInboundPublisher(redisClient, cfg.InboundStream, cfg.InboundStreamMaxLen)
	hub := ws.NewHub()
	handler := ws.NewHandler(hub, inboundPub, presenceRepo, roomCacheRepo, log)
	verifier := auth.NewJWTVerifier(cfg.JWTSecret)
	upgrader := ws.NewUpgrader(
		cfg.AllowedOrigins,
		verifier,
		tokenBlacklistRepo,
		hub,
		handler,
		presenceRepo,
		cfg.PingInterval,
		cfg.PongWait,
		log,
	)

	workerCtx, cancelWorkers := context.WithCancel(context.Background())
	var workerWG sync.WaitGroup
	outboundSub := broker.NewOutboundSubscriber(redisClient, cfg.OutboundChannel, hub, roomCacheRepo, log)
	workerWG.Add(1)
	go func() {
		defer workerWG.Done()
		outboundSub.Start(workerCtx)
	}()

	srv := &http.Server{
		Addr:              ":" + cfg.Port,
		Handler:           server.NewRouter(upgrader, redisClient),
		ReadHeaderTimeout: 10 * time.Second,
	}

	serverErr := make(chan error, 1)
	go func() {
		log.Info(
			"starting realtime-gateway",
			"port", cfg.Port,
			"redis", cfg.RedisAddr,
			"pingInterval", cfg.PingInterval.String(),
			"inboundStreamMaxLen", cfg.InboundStreamMaxLen,
		)
		if err := srv.ListenAndServe(); err != nil && !errors.Is(err, http.ErrServerClosed) {
			serverErr <- err
		}
	}()

	server.WaitForShutdown(srv, serverErr, cancelWorkers, &workerWG, hub, redisClient, cfg.ShutdownTimeout, log)
}
