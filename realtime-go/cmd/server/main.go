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
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/service"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/ws"
	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/logger"
	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
)

func main() {
	cfg := config.Load()
	log := logger.New(cfg.LogLevel)
	m := metrics.New()

	redisClient := broker.NewRedisClient(cfg.RedisAddr, cfg.RedisPassword)
	presenceRepo := repository.NewPresenceRedisRepository(redisClient, cfg.PresenceChannel)
	roomCacheRepo := repository.NewRoomCacheRedisRepository(redisClient)
	tokenBlacklistRepo := repository.NewTokenBlacklistRedisRepository(redisClient)

	inboundPub := broker.NewInboundPublisher(redisClient, cfg.InboundStream, cfg.InboundStreamMaxLen)
	hub := ws.NewHubWithMetrics(m)
	presenceSvc := service.NewPresenceService(hub, presenceRepo, log)
	chatSvc := service.NewChatService(hub, inboundPub, roomCacheRepo, presenceSvc, log)

	rateLimiter := ws.NewRateLimiter(ws.RateLimitConfig{
		MaxTabsPerUser:    cfg.MaxTabsPerUser,
		MessageBurst:      cfg.MessageBurst,
		MessageRatePerSec: cfg.MessageRatePerSec,
		TypingBurst:       cfg.TypingBurst,
		TypingRatePerSec:  cfg.TypingRatePerSec,
	})

	handler := ws.NewHandler(chatSvc, rateLimiter, m, log)
	verifier := auth.NewJWTVerifier(cfg.JWTSecret)
	upgrader := ws.NewUpgrader(
		cfg.AllowedOrigins,
		verifier,
		tokenBlacklistRepo,
		hub,
		handler,
		presenceSvc,
		rateLimiter,
		m,
		cfg.PingInterval,
		cfg.PongWait,
		log,
	)

	workerCtx, cancelWorkers := context.WithCancel(context.Background())
	var workerWG sync.WaitGroup
	outboundSub := broker.NewOutboundSubscriber(redisClient, cfg.OutboundChannel, hub, roomCacheRepo, m, log)
	workerWG.Add(1)
	go func() {
		defer workerWG.Done()
		outboundSub.Start(workerCtx)
	}()

	router := server.NewRouter(upgrader, redisClient, server.RouterOptions{
		EnableDocs:   !cfg.IsProduction(),
		DocsSpecPath: cfg.DocsSpecPath,
		ContractsDir: cfg.ContractsDir,
		Metrics:      m,
	})

	srv := &http.Server{
		Addr:              ":" + cfg.Port,
		Handler:           router,
		ReadHeaderTimeout: 10 * time.Second,
	}

	serverErr := make(chan error, 1)
	go func() {
		log.Info(
			"starting realtime-gateway",
			"env", cfg.AppEnv,
			"port", cfg.Port,
			"redis", cfg.RedisAddr,
			"docsEnabled", !cfg.IsProduction(),
			"pingInterval", cfg.PingInterval.String(),
			"inboundStreamMaxLen", cfg.InboundStreamMaxLen,
		)
		if err := srv.ListenAndServe(); err != nil && !errors.Is(err, http.ErrServerClosed) {
			serverErr <- err
		}
	}()

	server.WaitForShutdown(srv, serverErr, cancelWorkers, &workerWG, hub, redisClient, cfg.ShutdownTimeout, log)
}
