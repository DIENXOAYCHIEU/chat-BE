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
	Username     string
	Role         string
	conn         *websocket.Conn
	hub          *Hub
	handler      *Handler
	send         chan []byte
	pingInterval time.Duration
	log          *slog.Logger
	closeOnce    sync.Once
	onDisconnect func(client *Client)
}

func NewClient(
	username string,
	role string,
	conn *websocket.Conn,
	hub *Hub,
	handler *Handler,
	pingInterval time.Duration,
	log *slog.Logger,
	onDisconnect func(client *Client),
) *Client {
	return &Client{
		Username:     username,
		Role:         role,
		conn:         conn,
		hub:          hub,
		handler:      handler,
		send:         make(chan []byte, sendBufSize),
		pingInterval: pingInterval,
		log:          log,
		onDisconnect: onDisconnect,
	}
}

func (c *Client) Enqueue(msg []byte) {
	select {
	case c.send <- msg:
	default:
		c.log.Warn("client send buffer full, dropping message", "username", c.Username)
	}
}

func (c *Client) Close() {
	c.closeOnce.Do(func() {
		close(c.send)
		_ = c.conn.Close()
	})
}

func (c *Client) ReadPump() {
	defer func() {
		if c.onDisconnect != nil {
			c.onDisconnect(c)
		}
		c.Close()
	}()

	pongWait := c.pingInterval + 15*time.Second
	c.conn.SetReadLimit(maxMessageSize)
	_ = c.conn.SetReadDeadline(time.Now().Add(pongWait))
	c.conn.SetPongHandler(func(string) error {
		return c.conn.SetReadDeadline(time.Now().Add(pongWait))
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
				_ = c.conn.WriteMessage(websocket.CloseMessage, []byte{})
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
