package main

import (
	"context"
	"errors"
	"net/http"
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

	inboundPub := broker.NewInboundPublisher(redisClient, cfg.InboundStream)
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
		log,
	)

	workerCtx, cancelWorkers := context.WithCancel(context.Background())
	outboundSub := broker.NewOutboundSubscriber(redisClient, cfg.OutboundChannel, hub, roomCacheRepo, log)
	go outboundSub.Start(workerCtx)

	srv := &http.Server{
		Addr:              ":" + cfg.Port,
		Handler:           server.NewRouter(upgrader, redisClient),
		ReadHeaderTimeout: 10 * time.Second,
	}

	go func() {
		log.Info("starting realtime-gateway", "port", cfg.Port, "redis", cfg.RedisAddr)
		if err := srv.ListenAndServe(); err != nil && !errors.Is(err, http.ErrServerClosed) {
			log.Error("http server failed", "error", err)
			cancelWorkers()
		}
	}()

	server.WaitForShutdown(srv, cancelWorkers, hub, redisClient, log)
}
