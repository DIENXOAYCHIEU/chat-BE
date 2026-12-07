package main

import (
	"encoding/json"
	"flag"
	"fmt"
	"os"
	"path/filepath"
	"reflect"
	"strings"

	"github.com/dienxoaychieu/chat/realtime-gateway/internal/domain"
	"github.com/invopop/jsonschema"
	"github.com/swaggest/go-asyncapi/reflector/asyncapi-2.4.0"
	"github.com/swaggest/go-asyncapi/spec-2.4.0"
)

type channelSpec struct {
	name        string
	description string
	publish     *asyncapi.MessageSample
	subscribe   *asyncapi.MessageSample
}

type jsonSchemaTarget struct {
	filename string
	title    string
	desc     string
	sample   any
	extraDir string
}

func main() {
	asyncOutFlag := flag.String("out", "docs/asyncapi.json,../contracts/realtime/asyncapi.json", "Comma-separated output file paths for generated AsyncAPI JSON")
	contractsDirFlag := flag.String("contracts-dir", "../contracts/realtime", "Comma-separated directories for generated JSON Schema contract files")
	presenceOutFlag := flag.String("presence-out", "../contracts/presence/presence-event.json", "Optional output path for presence-event.json")
	flag.Parse()

	// 1. Xuất JSON Schema bằng invopop/jsonschema cho Java (jsonschema2pojo) & tài liệu /docs/ws
	if err := generateJSONSchemas(*contractsDirFlag, *presenceOutFlag); err != nil {
		fmt.Fprintf(os.Stderr, "failed to generate JSON schemas: %v\n", err)
		os.Exit(1)
	}

	// 2. Xuất đặc tả AsyncAPI 2.4.0 bằng swaggest/go-asyncapi
	if err := generateAsyncAPISpec(*asyncOutFlag); err != nil {
		fmt.Fprintf(os.Stderr, "failed to generate AsyncAPI spec: %v\n", err)
		os.Exit(1)
	}
}

func newSchemaReflector() *jsonschema.Reflector {
	rawMessageType := reflect.TypeOf(json.RawMessage{})
	r := &jsonschema.Reflector{
		ExpandedStruct:            true,
		DoNotReference:            true,
		AllowAdditionalProperties: true,
		Mapper: func(t reflect.Type) *jsonschema.Schema {
			if t == rawMessageType {
				return &jsonschema.Schema{
					Type:        "object",
					Description: "Dynamic JSON payload",
				}
			}
			return nil
		},
	}
	_ = r.AddGoComments("github.com/dienxoaychieu/chat/realtime-gateway", "./internal/domain")
	return r
}

func newWebSocketCatalogReflector() *jsonschema.Reflector {
	rawMessageType := reflect.TypeOf(json.RawMessage{})
	r := &jsonschema.Reflector{
		ExpandedStruct:            true,
		DoNotReference:            true,
		AllowAdditionalProperties: true,
		Mapper: func(t reflect.Type) *jsonschema.Schema {
			if t == rawMessageType {
				// Trả về schema mở (z.any()) để hỗ trợ data: object | number | null
				return &jsonschema.Schema{}
			}
			return nil
		},
	}
	_ = r.AddGoComments("github.com/dienxoaychieu/chat/realtime-gateway", "./internal/domain")
	return r
}

// applyPointerNullability tự động cho phép giá trị null đối với các field con trỏ (*T) trong Go struct.
func applyPointerNullability(schema *jsonschema.Schema, t reflect.Type) {
	if schema == nil || t == nil {
		return
	}
	for t.Kind() == reflect.Pointer {
		t = t.Elem()
	}
	if t.Kind() != reflect.Struct || schema.Properties == nil {
		return
	}

	for i := 0; i < t.NumField(); i++ {
		sf := t.Field(i)
		jsonTag := sf.Tag.Get("json")
		if jsonTag == "-" {
			continue
		}
		jsonName := strings.Split(jsonTag, ",")[0]
		if jsonName == "" {
			jsonName = sf.Name
		}

		propSchema, ok := schema.Properties.Get(jsonName)
		if !ok || propSchema == nil {
			continue
		}

		if sf.Type.Kind() == reflect.Pointer {
			// Bọc anyOf với null để json-schema-to-zod sinh z.union([..., z.null()]) gọn nhẹ
			if len(propSchema.OneOf) == 0 && len(propSchema.AnyOf) == 0 && propSchema.Type != "" {
				clone := *propSchema
				schema.Properties.Set(jsonName, &jsonschema.Schema{
					AnyOf: []*jsonschema.Schema{
						&clone,
						{Type: "null"},
					},
				})
			}
		} else if sf.Type.Kind() == reflect.Struct {
			applyPointerNullability(propSchema, sf.Type)
		} else if sf.Type.Kind() == reflect.Slice && sf.Type.Elem().Kind() == reflect.Struct && propSchema.Items != nil {
			applyPointerNullability(propSchema.Items, sf.Type.Elem())
		}
	}
}

func generateJSONSchemas(contractsDirsRaw, presenceOut string) error {
	reflector := newSchemaReflector()

	targets := []jsonSchemaTarget{
		{
			filename: "inbound-client-event.json",
			title:    "InboundEnvelope",
			desc:     "Hợp đồng JSON thống nhất từ Client -> Go Gateway -> Redis Stream (chat:inbound) -> Spring Boot",
			sample:   &domain.InboundClientEvent{},
		},
		{
			filename: "outbound-push-event.json",
			title:    "RealtimePushEvent",
			desc:     "Hợp đồng JSON cho sự kiện đẩy từ Spring Boot -> Redis Pub/Sub (chat:outbound) -> Go Gateway -> Client",
			sample:   &domain.OutboundPushEvent{},
		},
		{
			filename: "presence-event.json",
			title:    "PresenceEvent",
			desc:     "Hợp đồng JSON báo trạng thái Online/Offline từ Go Gateway -> Redis Pub/Sub (chat:presence) -> Spring Boot",
			sample:   &domain.PresenceEvent{},
			extraDir: presenceOut,
		},
		{
			filename: "client-frame.json",
			title:    "ClientFrame",
			desc:     "Hợp đồng gói tin JSON Client gửi trực tiếp qua WebSocket (/ws) tới Go Gateway",
			sample:   &domain.ClientFrame{},
		},
	}

	dirs := splitNonEmpty(contractsDirsRaw)
	for _, target := range targets {
		schema := reflector.Reflect(target.sample)
		schema.ID = jsonschema.ID("https://dienxoaychieu.com/contracts/realtime/" + target.filename)
		schema.Title = target.title
		schema.Description = target.desc

		raw, err := marshalPretty(schema)
		if err != nil {
			return fmt.Errorf("marshal %s: %w", target.filename, err)
		}

		for _, dir := range dirs {
			outPath := filepath.Join(dir, target.filename)
			if err := writeFileWithDir(outPath, raw); err != nil {
				return err
			}
			fmt.Printf("generated JSON schema: %s\n", outPath)
		}

		if strings.TrimSpace(target.extraDir) != "" {
			if err := writeFileWithDir(strings.TrimSpace(target.extraDir), raw); err != nil {
				return err
			}
			fmt.Printf("generated JSON schema: %s\n", strings.TrimSpace(target.extraDir))
		}
	}

	// Xuất thêm catalog schema tổng hợp cho toàn bộ payload WebSocket (tự động xử lý pointer -> nullable cho json-schema-to-zod)
	catalogReflector := newWebSocketCatalogReflector()
	reflectForCatalog := func(sample any) *jsonschema.Schema {
		s := catalogReflector.Reflect(sample)
		applyPointerNullability(s, reflect.TypeOf(sample))
		return s
	}

	catalog := map[string]any{
		"$schema":     "https://json-schema.org/draft/2020-12/schema",
		"title":       "WebSocketEventCatalog",
		"version":     domain.EventContractVersion,
		"description": "Danh mục toàn bộ cấu trúc payload sự kiện WebSocket sinh tự động từ internal/domain",
		"definitions": map[string]any{
			"WebSocketPayload":               reflectForCatalog(&domain.WebSocketPayload{}),
			"InboundMessagePayload":          reflectForCatalog(&domain.InboundMessagePayload{}),
			"InboundReadReceiptPayload":      reflectForCatalog(&domain.InboundReadReceiptPayload{}),
			"MessagePayload":                 reflectForCatalog(&domain.MessagePayload{}),
			"MessageReactionEventPayload":    reflectForCatalog(&domain.MessageReactionEventPayload{}),
			"PinnedMessagePayload":           reflectForCatalog(&domain.PinnedMessagePayload{}),
			"MessageUnpinnedPayload":         reflectForCatalog(&domain.MessageUnpinnedPayload{}),
			"TypingEventPayload":             reflectForCatalog(&domain.TypingEventPayload{}),
			"NotificationPayload":            reflectForCatalog(&domain.NotificationPayload{}),
			"NotificationUnreadCountPayload": reflectForCatalog(&domain.NotificationUnreadCountPayload{}),
			"PresenceUpdatePayload":          reflectForCatalog(&domain.PresenceUpdatePayload{}),
			"ForceDisconnectPayload":         reflectForCatalog(&domain.ForceDisconnectPayload{}),
			"ErrorPayload":                   reflectForCatalog(&domain.ErrorPayload{}),
		},
	}

	catalogBytes, err := marshalPretty(catalog)
	if err != nil {
		return fmt.Errorf("marshal websocket-events-schema.json: %w", err)
	}
	for _, dir := range dirs {
		outPath := filepath.Join(dir, "websocket-events-schema.json")
		if err := writeFileWithDir(outPath, catalogBytes); err != nil {
			return err
		}
		fmt.Printf("generated JSON schema catalog: %s\n", outPath)
	}

	return nil
}

func generateAsyncAPISpec(outFlag string) error {
	doc := spec.AsyncAPI{
		ID: "urn:dienxoaychieu:chat:realtime-gateway",
		Info: spec.Info{
			Title:       "Chat Realtime WebSocket API",
			Version:     domain.EventContractVersion,
			Description: "AsyncAPI 2.4.0 specification auto-generated from Go structs in internal/domain.",
		},
		DefaultContentType: "application/json",
	}

	doc.AddServer("gateway-dev", spec.Server{
		URL:         "localhost/ws",
		Protocol:    "ws",
		Description: "Nginx Gateway WebSocket endpoint (Dev / Staging)",
	})
	doc.AddServer("realtime-direct", spec.Server{
		URL:         "localhost:8081/ws",
		Protocol:    "ws",
		Description: "Direct Go Realtime Gateway endpoint (Local)",
	})

	reflector := asyncapi.Reflector{
		Schema: &doc,
	}

	specs := buildChannelSpecs()
	inboundMsgRefs := make([]spec.Message, 0)
	outboundMsgRefs := make([]spec.Message, 0)
	seenInbound := make(map[string]bool)
	seenOutbound := make(map[string]bool)

	for _, cs := range specs {
		info := asyncapi.ChannelInfo{
			Name:      cs.name,
			Publish:   cs.publish,
			Subscribe: cs.subscribe,
			BaseChannelItem: &spec.ChannelItem{
				Description: cs.description,
			},
		}
		if err := reflector.AddChannel(info); err != nil {
			return fmt.Errorf("add channel %s: %w", cs.name, err)
		}
		if !strings.HasPrefix(cs.name, "ws/") {
			continue
		}
		ch := doc.Channels[cs.name]
		if ch.Publish != nil && ch.Publish.Message != nil && ch.Publish.Message.Reference != nil {
			ref := ch.Publish.Message.Reference.Ref
			if !seenInbound[ref] {
				seenInbound[ref] = true
				inboundMsgRefs = append(inboundMsgRefs, spec.Message{
					Reference: ch.Publish.Message.Reference,
				})
			}
		}
		if ch.Subscribe != nil && ch.Subscribe.Message != nil && ch.Subscribe.Message.Reference != nil {
			ref := ch.Subscribe.Message.Reference.Ref
			if !seenOutbound[ref] {
				seenOutbound[ref] = true
				outboundMsgRefs = append(outboundMsgRefs, spec.Message{
					Reference: ch.Subscribe.Message.Reference,
				})
			}
		}
	}

	doc.WithChannelsItem("/ws", spec.ChannelItem{
		Description: "Endpoint WebSocket chính: client gửi frame (publish) và nhận sự kiện đẩy (subscribe).",
		Publish: &spec.Operation{
			ID:      "sendClientFrame",
			Summary: "Client gửi frame WebSocket lên Go Gateway",
			Message: &spec.Message{
				OneOf1: &spec.MessageOneOf1{
					OneOf0: &spec.MessageOneOf1OneOf0{
						OneOf: inboundMsgRefs,
					},
				},
			},
		},
		Subscribe: &spec.Operation{
			ID:      "receiveServerEvent",
			Summary: "Go Gateway đẩy sự kiện realtime xuống FE",
			Message: &spec.Message{
				OneOf1: &spec.MessageOneOf1{
					OneOf0: &spec.MessageOneOf1OneOf0{
						OneOf: outboundMsgRefs,
					},
				},
			},
		},
	})

	raw, err := marshalPretty(doc)
	if err != nil {
		return fmt.Errorf("marshal AsyncAPI JSON: %w", err)
	}

	for _, path := range splitNonEmpty(outFlag) {
		if err := writeFileWithDir(path, raw); err != nil {
			return err
		}
		fmt.Printf("generated AsyncAPI schema: %s\n", path)
	}
	return nil
}

func marshalPretty(v any) ([]byte, error) {
	raw, err := json.MarshalIndent(v, "", "  ")
	if err != nil {
		return nil, err
	}
	return append(raw, '\n'), nil
}

func writeFileWithDir(path string, raw []byte) error {
	if dir := filepath.Dir(path); dir != "" && dir != "." {
		if err := os.MkdirAll(dir, 0o755); err != nil {
			return fmt.Errorf("create dir for %s: %w", path, err)
		}
	}
	if err := os.WriteFile(path, raw, 0o644); err != nil {
		return fmt.Errorf("write %s: %w", path, err)
	}
	return nil
}

func splitNonEmpty(raw string) []string {
	parts := strings.Split(raw, ",")
	out := make([]string, 0, len(parts))
	for _, p := range parts {
		if trimmed := strings.TrimSpace(p); trimmed != "" {
			out = append(out, trimmed)
		}
	}
	return out
}

func outboundSample(event domain.OutboundEventType, summary, desc string, sample any) *asyncapi.MessageSample {
	return &asyncapi.MessageSample{
		MessageEntity: spec.MessageEntity{
			Name:        string(event),
			Title:       string(event),
			Summary:     summary,
			Description: desc,
			ContentType: "application/json",
		},
		MessageSample: sample,
	}
}

func inboundSample(frame domain.FrameType, summary, desc string, sample any) *asyncapi.MessageSample {
	return &asyncapi.MessageSample{
		MessageEntity: spec.MessageEntity{
			Name:        string(frame),
			Title:       string(frame),
			Summary:     summary,
			Description: desc,
			ContentType: "application/json",
		},
		MessageSample: sample,
	}
}

func buildChannelSpecs() []channelSpec {
	return []channelSpec{
		{
			name:        "ws/inbound/MESSAGE",
			description: "Client gửi tin nhắn chat mới vào phòng",
			publish: inboundSample(
				domain.FrameMessage,
				"Gửi tin nhắn mới",
				"Frame type=MESSAGE kèm roomId và InboundMessagePayload",
				new(domain.TypedClientFrame[domain.InboundMessagePayload]),
			),
		},
		{
			name:        "ws/inbound/READ_RECEIPT",
			description: "Client đánh dấu đã đọc tới tin nhắn cụ thể trong phòng",
			publish: inboundSample(
				domain.FrameReadReceipt,
				"Đánh dấu đã đọc",
				"Frame type=READ_RECEIPT kèm roomId và InboundReadReceiptPayload",
				new(domain.TypedClientFrame[domain.InboundReadReceiptPayload]),
			),
		},
		{
			name:        "ws/inbound/TYPING",
			description: "Client gửi trạng thái đang nhập tin nhắn (TYPING_START / TYPING_STOP / TYPING / SUBSCRIBE / UNSUBSCRIBE / PING)",
			publish: inboundSample(
				domain.FrameTyping,
				"Frame điều khiển & typing từ client",
				"ClientFrame dùng cho TYPING_START, TYPING_STOP, SUBSCRIBE, UNSUBSCRIBE, PING hoặc TYPING",
				new(domain.TypedClientFrame[domain.TypingPayload]),
			),
		},
		{
			name:        "ws/outbound/rooms.{roomId}/NEW_MESSAGE",
			description: "Đẩy tin nhắn mới tới thành viên phòng (/topic/rooms.{roomId})",
			subscribe: outboundSample(
				domain.OutboundEventNewMessage,
				"Tin nhắn mới trong phòng",
				"Sự kiện NEW_MESSAGE phát khi có tin nhắn mới được lưu",
				new(domain.TypedSocketEnvelope[domain.MessagePayload]),
			),
		},
		{
			name:        "ws/outbound/rooms.{roomId}/MESSAGE_UPDATED",
			description: "Đẩy cập nhật nội dung tin nhắn (/topic/rooms.{roomId})",
			subscribe: outboundSample(
				domain.OutboundEventMessageUpdated,
				"Cập nhật tin nhắn",
				"Sự kiện MESSAGE_UPDATED khi người gửi chỉnh sửa tin nhắn",
				new(domain.TypedSocketEnvelope[domain.MessagePayload]),
			),
		},
		{
			name:        "ws/outbound/rooms.{roomId}/MESSAGE_DELETED",
			description: "Đẩy sự kiện thu hồi/xóa tin nhắn (/topic/rooms.{roomId})",
			subscribe: outboundSample(
				domain.OutboundEventMessageDeleted,
				"Xóa / thu hồi tin nhắn",
				"Sự kiện MESSAGE_DELETED khi tin nhắn bị xóa mềm",
				new(domain.TypedSocketEnvelope[domain.MessagePayload]),
			),
		},
		{
			name:        "ws/outbound/rooms.{roomId}/MESSAGE_REACTION_UPDATED",
			description: "Đẩy cập nhật cảm xúc tin nhắn (/topic/rooms.{roomId})",
			subscribe: outboundSample(
				domain.OutboundEventMessageReactionUpdated,
				"Cập nhật reaction tin nhắn",
				"Sự kiện MESSAGE_REACTION_UPDATED khi thành viên thả hoặc gỡ emoji",
				new(domain.TypedSocketEnvelope[domain.MessageReactionEventPayload]),
			),
		},
		{
			name:        "ws/outbound/rooms.{roomId}/MESSAGE_PINNED",
			description: "Đẩy sự kiện ghim tin nhắn (/topic/rooms.{roomId})",
			subscribe: outboundSample(
				domain.OutboundEventMessagePinned,
				"Ghim tin nhắn",
				"Sự kiện MESSAGE_PINNED khi một tin nhắn được ghim trong phòng",
				new(domain.TypedSocketEnvelope[domain.PinnedMessagePayload]),
			),
		},
		{
			name:        "ws/outbound/rooms.{roomId}/MESSAGE_UNPINNED",
			description: "Đẩy sự kiện bỏ ghim tin nhắn (/topic/rooms.{roomId})",
			subscribe: outboundSample(
				domain.OutboundEventMessageUnpinned,
				"Bỏ ghim tin nhắn",
				"Sự kiện MESSAGE_UNPINNED khi một tin nhắn bị gỡ ghim khỏi phòng",
				new(domain.TypedSocketEnvelope[domain.MessageUnpinnedPayload]),
			),
		},
		{
			name:        "ws/outbound/rooms.{roomId}/TYPING",
			description: "Đẩy trạng thái đang gõ phím TYPING_START / TYPING_STOP (/topic/rooms.{roomId})",
			subscribe: outboundSample(
				domain.OutboundEventTypingStart,
				"Trạng thái đang nhập (TYPING_START / TYPING_STOP)",
				"Phát tới các thành viên trong phòng khi có người bắt đầu hoặc dừng nhập",
				new(domain.TypedSocketEnvelope[domain.TypingEventPayload]),
			),
		},
		{
			name:        "ws/outbound/notifications/NOTIFICATION_EVENT",
			description: "Đẩy thông báo NEW_NOTIFICATION / NOTIFICATION_UPDATED / NOTIFICATION_READ / NOTIFICATION_DELETED",
			subscribe: outboundSample(
				domain.OutboundEventNewNotification,
				"Thông báo cá nhân hoặc toàn cục",
				"Dùng chung NotificationPayload cho NEW_NOTIFICATION, NOTIFICATION_UPDATED, NOTIFICATION_READ, NOTIFICATION_DELETED",
				new(domain.TypedSocketEnvelope[domain.NotificationPayload]),
			),
		},
		{
			name:        "ws/outbound/notifications/NOTIFICATIONS_READ_ALL",
			description: "Đồng bộ đã đọc tất cả thông báo (/queue/notifications)",
			subscribe: outboundSample(
				domain.OutboundEventNotificationsReadAll,
				"Đọc tất cả thông báo",
				"Trả về unreadCount = 0 cho tất cả tab của user",
				new(domain.TypedSocketEnvelope[domain.NotificationUnreadCountPayload]),
			),
		},
		{
			name:        "ws/outbound/notifications/ROOM_MESSAGE_NOTIFICATIONS_READ",
			description: "Đồng bộ đã đọc thông báo tin nhắn của một phòng (/queue/notifications)",
			subscribe: outboundSample(
				domain.OutboundEventRoomMessageNotificationsRead,
				"Đã đọc thông báo phòng",
				"Data chứa roomId (number) của phòng vừa đọc hết thông báo",
				new(domain.TypedSocketEnvelope[int64]),
			),
		},
		{
			name:        "ws/outbound/presence/PRESENCE_EVENT",
			description: "Đẩy sự kiện USER_ONLINE / USER_OFFLINE (/topic/presence)",
			subscribe: outboundSample(
				domain.OutboundEventUserOnline,
				"Cập nhật trạng thái trực tuyến",
				"Dùng chung PresenceUpdatePayload cho USER_ONLINE và USER_OFFLINE",
				new(domain.TypedSocketEnvelope[domain.PresenceUpdatePayload]),
			),
		},
		{
			name:        "ws/outbound/control/FORCE_DISCONNECT",
			description: "Cưỡng chế ngắt kết nối phiên (/queue/control)",
			subscribe: outboundSample(
				domain.OutboundEventForceDisconnect,
				"Ngắt kết nối bắt buộc",
				"Gateway gửi FORCE_DISCONNECT rồi đóng socket khi tài khoản bị khóa/thu hồi phiên",
				new(domain.TypedSocketEnvelope[domain.ForceDisconnectPayload]),
			),
		},
		{
			name:        "ws/outbound/gateway/ERROR",
			description: "Thông báo lỗi frame hoặc rate-limit từ Go Gateway",
			subscribe: outboundSample(
				domain.OutboundEventError,
				"Lỗi từ Go Gateway",
				"Trả về khi client gửi frame không hợp lệ, không có quyền phòng hoặc vượt rate limit",
				new(domain.TypedSocketEnvelope[domain.ErrorPayload]),
			),
		},
		{
			name:        "broker/chat:inbound",
			description: "Redis Stream chat:inbound từ Go Gateway tới core-spring",
			publish: &asyncapi.MessageSample{
				MessageEntity: spec.MessageEntity{
					Name:        "InboundClientEvent",
					Title:       "InboundClientEvent",
					Summary:     "Hợp đồng Redis Stream chat:inbound",
					ContentType: "application/json",
				},
				MessageSample: new(domain.InboundClientEvent),
			},
		},
		{
			name:        "broker/chat:outbound",
			description: "Redis Pub/Sub chat:outbound từ core-spring tới Go Gateway",
			subscribe: &asyncapi.MessageSample{
				MessageEntity: spec.MessageEntity{
					Name:        "OutboundPushEvent",
					Title:       "OutboundPushEvent",
					Summary:     "Hợp đồng Redis Pub/Sub chat:outbound",
					ContentType: "application/json",
				},
				MessageSample: new(domain.OutboundPushEvent),
			},
		},
		{
			name:        "broker/chat:presence",
			description: "Redis Pub/Sub chat:presence từ Go Gateway tới core-spring",
			publish: &asyncapi.MessageSample{
				MessageEntity: spec.MessageEntity{
					Name:        "PresenceEvent",
					Title:       "PresenceEvent",
					Summary:     "Hợp đồng Redis Pub/Sub chat:presence",
					ContentType: "application/json",
				},
				MessageSample: new(domain.PresenceEvent),
			},
		},
	}
}
