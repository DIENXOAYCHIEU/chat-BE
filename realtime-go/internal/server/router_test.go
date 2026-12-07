package server

import (
	"net/http"
	"net/http/httptest"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
)

func TestRouterDocsAndMetricsDevMode(t *testing.T) {
	m := metrics.New()
	m.IncActiveConnections()
	m.ObserveInbound("MESSAGE")

	tmpContracts := t.TempDir()
	_ = os.WriteFile(filepath.Join(tmpContracts, "inbound-client-event.json"), []byte(`{"title":"InboundEnvelope"}`), 0o644)
	_ = os.WriteFile(filepath.Join(tmpContracts, "realtime-events.ts"), []byte(`export interface WebSocketPayload {}`), 0o644)

	handler := NewRouter(nil, nil, RouterOptions{
		EnableDocs:   true,
		ContractsDir: tmpContracts,
		Metrics:      m,
	})

	// 1. /docs/ws trả về HTML AsyncAPI docs trong môi trường dev
	req := httptest.NewRequest(http.MethodGet, "/docs/ws", nil)
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusOK {
		t.Fatalf("expected 200 for GET /docs/ws, got %d", rec.Code)
	}
	if ct := rec.Header().Get("Content-Type"); !strings.Contains(ct, "text/html") {
		t.Fatalf("expected text/html for /docs/ws, got %q", ct)
	}

	// 2. /docs/ws/asyncapi.json trả về schema JSON hợp lệ
	reqSpec := httptest.NewRequest(http.MethodGet, "/docs/ws/asyncapi.json", nil)
	recSpec := httptest.NewRecorder()
	handler.ServeHTTP(recSpec, reqSpec)
	if recSpec.Code != http.StatusOK {
		t.Fatalf("expected 200 for GET /docs/ws/asyncapi.json, got %d", recSpec.Code)
	}
	if !strings.Contains(recSpec.Body.String(), `"asyncapi"`) {
		t.Fatalf("expected asyncapi JSON content, got %q", recSpec.Body.String())
	}

	// 3. /docs/ws/contracts và /docs/ws/contracts/{file} phục vụ thư mục contracts/realtime/
	reqList := httptest.NewRequest(http.MethodGet, "/docs/ws/contracts", nil)
	recList := httptest.NewRecorder()
	handler.ServeHTTP(recList, reqList)
	if recList.Code != http.StatusOK || !strings.Contains(recList.Body.String(), "inbound-client-event.json") {
		t.Fatalf("expected contract file list, got code=%d body=%q", recList.Code, recList.Body.String())
	}

	reqTS := httptest.NewRequest(http.MethodGet, "/docs/ws/contracts/realtime-events.ts", nil)
	recTS := httptest.NewRecorder()
	handler.ServeHTTP(recTS, reqTS)
	if recTS.Code != http.StatusOK || !strings.Contains(recTS.Body.String(), "WebSocketPayload") {
		t.Fatalf("expected realtime-events.ts, got code=%d body=%q", recTS.Code, recTS.Body.String())
	}

	// 4. /metrics trả về Prometheus metrics
	reqMetrics := httptest.NewRequest(http.MethodGet, "/metrics", nil)
	recMetrics := httptest.NewRecorder()
	handler.ServeHTTP(recMetrics, reqMetrics)
	if recMetrics.Code != http.StatusOK {
		t.Fatalf("expected 200 for GET /metrics, got %d", recMetrics.Code)
	}
	if !strings.Contains(recMetrics.Body.String(), "realtime_gateway_active_connections") {
		t.Fatalf("expected Prometheus active_connections metric in /metrics output")
	}
}

func TestRouterDocsDisabledInProduction(t *testing.T) {
	handler := NewRouter(nil, nil, RouterOptions{
		EnableDocs: false,
		Metrics:    metrics.New(),
	})

	for _, path := range []string{"/docs/ws", "/docs/ws/", "/docs/ws/asyncapi.json", "/docs/ws/contracts", "/docs/ws/contracts/realtime-events.ts"} {
		req := httptest.NewRequest(http.MethodGet, path, nil)
		rec := httptest.NewRecorder()
		handler.ServeHTTP(rec, req)
		if rec.Code != http.StatusNotFound {
			t.Fatalf("expected 404 in production for %s, got %d", path, rec.Code)
		}
	}
}
