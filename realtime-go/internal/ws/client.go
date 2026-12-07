package ws

import (
	"log/slog"
	"sync"
	"time"

	"github.com/gorilla/websocket"
)

const (
	writeWait      = 10 * time.Second
	maxMessageSize = 64 * 1024
	sendBufSize    = 256
)

type Client struct {
	UserID        int64
	Username      string
	Role          string
	conn          *websocket.Conn
	handler       *Handler
	send          chan []byte
	pingInterval  time.Duration
	pongWait      time.Duration
	log           *slog.Logger
	mu            sync.Mutex
	closed        bool
	connCloseOnce sync.Once
	onDisconnect  func(client *Client)
	onPong        func(client *Client)
}

func NewClient(
	userID int64,
	username string,
	role string,
	conn *websocket.Conn,
	handler *Handler,
	pingInterval time.Duration,
	pongWait time.Duration,
	log *slog.Logger,
	onDisconnect func(client *Client),
	onPong func(client *Client),
) *Client {
	if pongWait <= pingInterval {
		pongWait = pingInterval + 15*time.Second
	}
	return &Client{
		UserID:       userID,
		Username:     username,
		Role:         role,
		conn:         conn,
		handler:      handler,
		send:         make(chan []byte, sendBufSize),
		pingInterval: pingInterval,
		pongWait:     pongWait,
		log:          log,
		onDisconnect: onDisconnect,
		onPong:       onPong,
	}
}

func (c *Client) Enqueue(msg []byte) {
	c.mu.Lock()
	defer c.mu.Unlock()

	if c.closed {
		return
	}
	select {
	case c.send <- msg:
	default:
		c.log.Warn("client send buffer full, dropping message", "username", c.Username)
	}
}

// CloseGracefully gửi bản tin cuối (nếu có) trước khi đóng kênh gửi để WritePump xả hết rồi tự ngắt kết nối
func (c *Client) CloseGracefully(finalMsg []byte) {
	c.mu.Lock()
	if c.closed {
		c.mu.Unlock()
		return
	}
	if len(finalMsg) > 0 {
		select {
		case c.send <- finalMsg:
		default:
			c.log.Warn("client send buffer full during graceful close", "username", c.Username)
		}
	}
	c.closed = true
	close(c.send)
	c.mu.Unlock()
}

func (c *Client) Close() {
	c.mu.Lock()
	if !c.closed {
		c.closed = true
		close(c.send)
	}
	c.mu.Unlock()

	c.connCloseOnce.Do(func() {
		if c.conn != nil {
			_ = c.conn.Close()
		}
	})
}

func (c *Client) ReadPump() {
	defer func() {
		if c.onDisconnect != nil {
			c.onDisconnect(c)
		}
		c.Close()
	}()

	c.conn.SetReadLimit(maxMessageSize)
	_ = c.conn.SetReadDeadline(time.Now().Add(c.pongWait))
	c.conn.SetPongHandler(func(string) error {
		if err := c.conn.SetReadDeadline(time.Now().Add(c.pongWait)); err != nil {
			return err
		}
		if c.onPong != nil {
			c.onPong(c)
		}
		return nil
	})

	for {
		_, message, err := c.conn.ReadMessage()
		if err != nil {
			if websocket.IsUnexpectedCloseError(err, websocket.CloseGoingAway, websocket.CloseAbnormalClosure) {
				c.log.Debug("websocket unexpected close", "username", c.Username, "error", err)
			}
			break
		}
		c.handler.HandleFrame(c, message)
	}
}

func (c *Client) WritePump() {
	ticker := time.NewTicker(c.pingInterval)
	defer func() {
		ticker.Stop()
		c.Close()
	}()

	for {
		select {
		case message, ok := <-c.send:
			_ = c.conn.SetWriteDeadline(time.Now().Add(writeWait))
			if !ok {
				_ = c.conn.WriteMessage(
					websocket.CloseMessage,
					websocket.FormatCloseMessage(websocket.CloseGoingAway, ""),
				)
				return
			}
			if err := c.conn.WriteMessage(websocket.TextMessage, message); err != nil {
				return
			}

		case <-ticker.C:
			_ = c.conn.SetWriteDeadline(time.Now().Add(writeWait))
			if err := c.conn.WriteMessage(websocket.PingMessage, nil); err != nil {
				return
			}
		}
	}
}
