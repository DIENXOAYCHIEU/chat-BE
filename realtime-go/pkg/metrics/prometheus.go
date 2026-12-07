package metrics

import (
	"net/http"

	"github.com/prometheus/client_golang/prometheus"
	"github.com/prometheus/client_golang/prometheus/collectors"
	"github.com/prometheus/client_golang/prometheus/promhttp"
)

// Metrics chứa các Prometheus metrics cho kết nối WebSocket và throughput sự kiện realtime.
type Metrics struct {
	registry          *prometheus.Registry
	ActiveConnections prometheus.Gauge
	InboundMessages   *prometheus.CounterVec
	OutboundMessages  *prometheus.CounterVec
	DroppedMessages   *prometheus.CounterVec
}

// New khởi tạo Prometheus registry và các metric chuẩn cho realtime-gateway.
func New() *Metrics {
	reg := prometheus.NewRegistry()
	reg.MustRegister(
		collectors.NewGoCollector(),
		collectors.NewProcessCollector(collectors.ProcessCollectorOpts{}),
	)

	m := &Metrics{
		registry: reg,
		ActiveConnections: prometheus.NewGauge(prometheus.GaugeOpts{
			Namespace: "realtime_gateway",
			Name:      "active_connections",
			Help:      "Current number of active WebSocket connections.",
		}),
		InboundMessages: prometheus.NewCounterVec(prometheus.CounterOpts{
			Namespace: "realtime_gateway",
			Name:      "inbound_messages_total",
			Help:      "Total number of inbound WebSocket frames processed by event/frame type.",
		}, []string{"event"}),
		OutboundMessages: prometheus.NewCounterVec(prometheus.CounterOpts{
			Namespace: "realtime_gateway",
			Name:      "outbound_messages_total",
			Help:      "Total number of outbound realtime events pushed to WebSocket clients.",
		}, []string{"event"}),
		DroppedMessages: prometheus.NewCounterVec(prometheus.CounterOpts{
			Namespace: "realtime_gateway",
			Name:      "dropped_messages_total",
			Help:      "Total number of rejected or dropped WebSocket messages/connections by reason.",
		}, []string{"reason"}),
	}

	reg.MustRegister(
		m.ActiveConnections,
		m.InboundMessages,
		m.OutboundMessages,
		m.DroppedMessages,
	)

	return m
}

// Handler trả về HTTP handler phục vụ endpoint /metrics cho Prometheus scraper.
func (m *Metrics) Handler() http.Handler {
	return promhttp.HandlerFor(m.registry, promhttp.HandlerOpts{})
}

func (m *Metrics) IncActiveConnections() {
	if m != nil {
		m.ActiveConnections.Inc()
	}
}

func (m *Metrics) DecActiveConnections() {
	if m != nil {
		m.ActiveConnections.Dec()
	}
}

func (m *Metrics) ObserveInbound(event string) {
	if m != nil && event != "" {
		m.InboundMessages.WithLabelValues(event).Inc()
	}
}

func (m *Metrics) ObserveOutbound(event string) {
	if m != nil && event != "" {
		m.OutboundMessages.WithLabelValues(event).Inc()
	}
}

func (m *Metrics) ObserveDropped(reason string) {
	if m != nil && reason != "" {
		m.DroppedMessages.WithLabelValues(reason).Inc()
	}
}
