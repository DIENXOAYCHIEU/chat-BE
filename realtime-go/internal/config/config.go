package config

import (
	"net"
	"os"
	"strings"
	"time"
)

type Config struct {
	Port            string
	JWTSecret       string
	RedisAddr       string
	RedisPassword   string
	PingInterval    time.Duration
	AllowedOrigins  []string
	LogLevel        string
	OutboundChannel string
	InboundStream   string
	PresenceChannel string
}

func Load() Config {
	pingInterval := 25 * time.Second
	if raw := strings.TrimSpace(os.Getenv("PING_INTERVAL")); raw != "" {
		if parsed, err := time.ParseDuration(raw); err == nil && parsed > 0 {
			pingInterval = parsed
		}
	}

	originsRaw := getEnv("APP_ALLOWED_ORIGINS", "*")
	var origins []string
	for _, item := range strings.Split(originsRaw, ",") {
		trimmed := strings.TrimSpace(item)
		if trimmed != "" {
			origins = append(origins, trimmed)
		}
	}
	if len(origins) == 0 {
		origins = []string{"*"}
	}

	return Config{
		Port:            getEnv("PORT", getEnv("GO_GATEWAY_PORT", "8081")),
		JWTSecret:       getEnv("JWT_SECRET", "SECRET_KEY_123456789_SECRET_KEY_123456789"),
		RedisAddr:       resolveRedisAddr(),
		RedisPassword:   os.Getenv("REDIS_PASSWORD"),
		PingInterval:    pingInterval,
		AllowedOrigins:  origins,
		LogLevel:        getEnv("LOG_LEVEL", "INFO"),
		OutboundChannel: getEnv("REDIS_CHANNEL_OUTBOUND", "chat:outbound"),
		InboundStream:   getEnv("REDIS_STREAM_INBOUND", "chat:inbound"),
		PresenceChannel: getEnv("REDIS_CHANNEL_PRESENCE", "chat:presence"),
	}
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
