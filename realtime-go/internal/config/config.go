package config

import (
	"net"
	"os"
	"strconv"
	"strings"
	"time"
)

const (
	defaultPingInterval        = 30 * time.Second
	defaultPongWait            = 45 * time.Second
	defaultInboundStreamMaxLen = int64(10000)
	defaultShutdownTimeout     = 10 * time.Second
)

type Config struct {
	Port                string
	JWTSecret           string
	RedisAddr           string
	RedisPassword       string
	PingInterval        time.Duration
	PongWait            time.Duration
	AllowedOrigins      []string
	LogLevel            string
	OutboundChannel     string
	InboundStream       string
	InboundStreamMaxLen int64
	PresenceChannel     string
	ShutdownTimeout     time.Duration
}

func Load() Config {
	pingInterval := getDurationEnv("PING_INTERVAL", defaultPingInterval)
	pongWait := getDurationEnv("PONG_WAIT", defaultPongWait)
	if pongWait <= pingInterval {
		pongWait = pingInterval + 15*time.Second
	}

	return Config{
		Port:                getEnv("PORT", getEnv("GO_GATEWAY_PORT", "8081")),
		JWTSecret:           getEnv("JWT_SECRET", "SECRET_KEY_123456789_SECRET_KEY_123456789"),
		RedisAddr:           resolveRedisAddr(),
		RedisPassword:       os.Getenv("REDIS_PASSWORD"),
		PingInterval:        pingInterval,
		PongWait:            pongWait,
		AllowedOrigins:      parseAllowedOrigins(getEnv("APP_ALLOWED_ORIGINS", "*")),
		LogLevel:            getEnv("LOG_LEVEL", "INFO"),
		OutboundChannel:     getEnv("REDIS_CHANNEL_OUTBOUND", "chat:outbound"),
		InboundStream:       getEnv("REDIS_STREAM_INBOUND", "chat:inbound"),
		InboundStreamMaxLen: getInt64Env("REDIS_STREAM_INBOUND_MAXLEN", defaultInboundStreamMaxLen),
		PresenceChannel:     getEnv("REDIS_CHANNEL_PRESENCE", "chat:presence"),
		ShutdownTimeout:     getDurationEnv("SHUTDOWN_TIMEOUT", defaultShutdownTimeout),
	}
}

func parseAllowedOrigins(raw string) []string {
	var origins []string
	for _, item := range strings.Split(raw, ",") {
		trimmed := strings.TrimSpace(item)
		if trimmed != "" {
			origins = append(origins, trimmed)
		}
	}
	if len(origins) == 0 {
		return []string{"*"}
	}
	return origins
}

func resolveRedisAddr() string {
	if addr := strings.TrimSpace(os.Getenv("REDIS_ADDR")); addr != "" {
		return addr
	}
	host := getEnv("REDIS_HOST", "localhost")
	port := getEnv("REDIS_PORT", "6379")
	return net.JoinHostPort(host, port)
}

func getEnv(key, fallback string) string {
	if val := strings.TrimSpace(os.Getenv(key)); val != "" {
		return val
	}
	return fallback
}

func getDurationEnv(key string, fallback time.Duration) time.Duration {
	if raw := strings.TrimSpace(os.Getenv(key)); raw != "" {
		if parsed, err := time.ParseDuration(raw); err == nil && parsed > 0 {
			return parsed
		}
	}
	return fallback
}

func getInt64Env(key string, fallback int64) int64 {
	if raw := strings.TrimSpace(os.Getenv(key)); raw != "" {
		if parsed, err := strconv.ParseInt(raw, 10, 64); err == nil && parsed > 0 {
			return parsed
		}
	}
	return fallback
}
