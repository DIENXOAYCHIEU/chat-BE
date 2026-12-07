package ws

import (
	"context"
	"fmt"
	"io"
	"log/slog"
	"sync"
	"testing"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
)

func newTestLogger() *slog.Logger {
	return slog.New(slog.NewTextHandler(io.Discard, nil))
}

func newTestClient(userID int64, username string) *Client {
	return NewClient(
		userID,
		username,
		"USER",
		nil,
		nil,
		30*time.Second,
		45*time.Second,
		newTestLogger(),
		nil,
		nil,
	)
}

func TestHubConcurrentRegisterUnregisterAndBroadcast(t *testing.T) {
	m := metrics.New()
	hub := NewHubWithMetrics(m)

	const userCount = 30
	const tabsPerUser = 4
	const roomCount = 5

	var wg sync.WaitGroup
	clientsMu := sync.Mutex{}
	allClients := make([]*Client, 0, userCount*tabsPerUser)

	// 1. Đăng ký đồng thời nhiều user và nhiều tab + subscribe phòng
	for u := 0; u < userCount; u++ {
		username := fmt.Sprintf("user_%d", u)
		for tab := 0; tab < tabsPerUser; tab++ {
			wg.Add(1)
			go func(uid int64, uname string, rIdx int64) {
				defer wg.Done()
				c := newTestClient(uid, uname)
				hub.Register(c)
				hub.SubscribeRoom(uname, (rIdx%roomCount)+1)

				clientsMu.Lock()
				allClients = append(allClients, c)
				clientsMu.Unlock()
			}(int64(u+1), username, int64(u))
		}
	}
	wg.Wait()

	if got := hub.ConnectionCount(); got != userCount*tabsPerUser {
		t.Fatalf("expected %d active connections, got %d", userCount*tabsPerUser, got)
	}

	// 2. Bắn đồng thời SendToUsers, BroadcastToRoom, BroadcastAll và Subscribe/Unsubscribe
	for i := 0; i < 40; i++ {
		wg.Add(1)
		go func(iter int) {
			defer wg.Done()
			payload := []byte(fmt.Sprintf(`{"event":"NEW_MESSAGE","iter":%d}`, iter))
			hub.BroadcastToRoom(int64((iter%roomCount)+1), payload)
			hub.SendToUsers([]string{fmt.Sprintf("user_%d", iter%userCount)}, payload)
			hub.BroadcastAll(payload)
			hub.SubscribeRoom(fmt.Sprintf("user_%d", iter%userCount), int64((iter%roomCount)+1))
			hub.UnsubscribeRoom(fmt.Sprintf("user_%d", iter%userCount), int64(((iter+1)%roomCount)+1))
			_ = hub.IsUserOnline(fmt.Sprintf("user_%d", iter%userCount))
		}(i)
	}
	wg.Wait()

	// 3. Gỡ bỏ toàn bộ client đồng thời và kiểm tra không còn kết nối sót
	for _, c := range allClients {
		wg.Add(1)
		go func(client *Client) {
			defer wg.Done()
			hub.Unregister(client)
			client.Close()
		}(c)
	}
	wg.Wait()

	if got := hub.ConnectionCount(); got != 0 {
		t.Fatalf("expected 0 connections after unregister all, got %d", got)
	}
	for u := 0; u < userCount; u++ {
		if hub.IsUserOnline(fmt.Sprintf("user_%d", u)) {
			t.Fatalf("expected user_%d to be offline", u)
		}
	}
}

func TestHubRegisterWithTabLimitConcurrency(t *testing.T) {
	hub := NewHub()
	const maxTabs = 3
	const attempts = 20

	var wg sync.WaitGroup
	var mu sync.Mutex
	accepted := make([]*Client, 0, maxTabs)
	rejected := 0

	for i := 0; i < attempts; i++ {
		wg.Add(1)
		go func(idx int) {
			defer wg.Done()
			c := newTestClient(100, "alice")
			ok, _ := hub.RegisterWithLimit(c, maxTabs)
			mu.Lock()
			if ok {
				accepted = append(accepted, c)
			} else {
				rejected++
			}
			mu.Unlock()
		}(i)
	}
	wg.Wait()

	if len(accepted) != maxTabs {
		t.Fatalf("expected exactly %d accepted tabs, got %d (rejected=%d)", maxTabs, len(accepted), rejected)
	}
	if hub.UserConnectionCount("alice") != maxTabs {
		t.Fatalf("expected user connection count %d, got %d", maxTabs, hub.UserConnectionCount("alice"))
	}

	for _, c := range accepted {
		hub.Unregister(c)
		c.Close()
	}
	if hub.UserConnectionCount("alice") != 0 {
		t.Fatalf("expected 0 connections after cleanup")
	}
}

func TestHubDisconnectUserAndShutdown(t *testing.T) {
	hub := NewHub()
	c1 := newTestClient(1, "bob")
	c2 := newTestClient(1, "bob")
	c3 := newTestClient(2, "carol")

	if !hub.Register(c1) {
		t.Fatal("expected first connection of bob to mark online")
	}
	if hub.Register(c2) {
		t.Fatal("expected second connection of bob not to mark newly online")
	}
	hub.Register(c3)

	finalPayload := []byte(`{"event":"FORCE_DISCONNECT"}`)
	hub.DisconnectUser("bob", finalPayload)

	select {
	case msg, ok := <-c1.send:
		if !ok || string(msg) != string(finalPayload) {
			t.Fatalf("expected final payload on c1, got ok=%v msg=%q", ok, string(msg))
		}
	default:
		t.Fatal("expected final payload queued in c1")
	}

	// Kênh send của c1, c2 phải đã đóng sau bản tin cuối
	if _, ok := <-c1.send; ok {
		t.Fatal("expected c1 send channel closed after final payload")
	}
	if _, ok := <-c2.send; ok {
		// Đọc bản tin cuối trước rồi kiểm tra đóng
		if _, ok2 := <-c2.send; ok2 {
			t.Fatal("expected c2 send channel closed after final payload")
		}
	}

	hub.Unregister(c1)
	hub.Unregister(c2)

	// Test Shutdown đóng êm các kết nối còn lại
	ctx, cancel := context.WithTimeout(context.Background(), time.Second)
	defer cancel()
	hub.Shutdown(ctx)

	if _, ok := <-c3.send; ok {
		t.Fatal("expected c3 send channel closed on Shutdown")
	}
	hub.Unregister(c3)
}

func TestRateLimiterConcurrency(t *testing.T) {
	rl := NewRateLimiter(RateLimitConfig{
		MaxTabsPerUser:    5,
		MessageBurst:      5,
		MessageRatePerSec: 1,
		TypingBurst:       3,
		TypingRatePerSec:  1,
	})

	var wg sync.WaitGroup
	var mu sync.Mutex
	msgAllowed := 0
	typingAllowed := 0

	for i := 0; i < 20; i++ {
		wg.Add(1)
		go func() {
			defer wg.Done()
			if rl.AllowMessage("spammer") {
				mu.Lock()
				msgAllowed++
				mu.Unlock()
			}
			if rl.AllowTyping("spammer") {
				mu.Lock()
				typingAllowed++
				mu.Unlock()
			}
		}()
	}
	wg.Wait()

	if msgAllowed != 5 {
		t.Fatalf("expected 5 burst messages allowed, got %d", msgAllowed)
	}
	if typingAllowed != 3 {
		t.Fatalf("expected 3 burst typing events allowed, got %d", typingAllowed)
	}

	rl.Remove("spammer")
	if !rl.AllowMessage("spammer") {
		t.Fatal("expected fresh bucket after Remove")
	}
}
