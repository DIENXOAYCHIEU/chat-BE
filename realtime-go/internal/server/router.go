package server

import (
	"bytes"
	"context"
	"encoding/json"
	"net/http"
	"os"
	"path/filepath"
	"sort"
	"strings"
	"time"

	"github.com/dienxoaychieu/chat/realtime-gateway/docs"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/broker"
	"github.com/dienxoaychieu/chat/realtime-gateway/internal/ws"
	"github.com/dienxoaychieu/chat/realtime-gateway/pkg/metrics"
	"github.com/redis/go-redis/v9"
)

// RouterOptions cấu hình các route mở rộng trên HTTP server (docs dev/staging & Prometheus metrics).
type RouterOptions struct {
	EnableDocs   bool
	DocsSpecPath string
	ContractsDir string
	Metrics      *metrics.Metrics
}

func NewRouter(upgrader *ws.Upgrader, redisClient *redis.Client, opts RouterOptions) http.Handler {
	mux := http.NewServeMux()

	mux.Handle("/ws", upgrader)

	mux.HandleFunc("GET /healthz", func(w http.ResponseWriter, r *http.Request) {
		writeJSON(w, http.StatusOK, map[string]string{"status": "ok"})
	})

	mux.HandleFunc("GET /readyz", func(w http.ResponseWriter, r *http.Request) {
		ctx, cancel := context.WithTimeout(r.Context(), 2*time.Second)
		defer cancel()

		if err := broker.PingRedis(ctx, redisClient); err != nil {
			writeJSON(w, http.StatusServiceUnavailable, map[string]string{
				"status": "not_ready",
				"error":  err.Error(),
			})
			return
		}
		writeJSON(w, http.StatusOK, map[string]string{"status": "ready"})
	})

	if opts.Metrics != nil {
		mux.Handle("GET /metrics", opts.Metrics.Handler())
	}

	if opts.EnableDocs {
		registerAsyncAPIDocsRoutes(mux, opts.DocsSpecPath, opts.ContractsDir)
	}

	return mux
}

func registerAsyncAPIDocsRoutes(mux *http.ServeMux, specPath, contractsDir string) {
	serveSpec := func(w http.ResponseWriter, r *http.Request) {
		specBytes := loadAsyncAPISpec(specPath)
		w.Header().Set("Content-Type", "application/json; charset=utf-8")
		w.Header().Set("Cache-Control", "no-store")
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write(specBytes)
	}

	serveContractsList := func(w http.ResponseWriter, r *http.Request) {
		files := listContractFiles(contractsDir)
		writeJSON(w, http.StatusOK, map[string]any{
			"directory": "contracts/realtime",
			"files":     files,
		})
	}

	serveContractFile := func(w http.ResponseWriter, r *http.Request) {
		name := filepath.Base(strings.TrimSpace(r.PathValue("file")))
		if name == "" || name == "." || name == ".." || (!strings.HasSuffix(name, ".json") && !strings.HasSuffix(name, ".ts")) {
			http.NotFound(w, r)
			return
		}

		raw, ok := readContractFile(contractsDir, name)
		if !ok {
			if name == "asyncapi.json" {
				serveSpec(w, r)
				return
			}
			http.NotFound(w, r)
			return
		}

		contentType := "application/json; charset=utf-8"
		if strings.HasSuffix(name, ".ts") {
			contentType = "text/typescript; charset=utf-8"
		}
		w.Header().Set("Content-Type", contentType)
		w.Header().Set("Cache-Control", "no-store")
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write(raw)
	}

	serveDocsPage := func(w http.ResponseWriter, r *http.Request) {
		accept := strings.ToLower(r.Header.Get("Accept"))
		if strings.Contains(accept, "application/json") && !strings.Contains(accept, "text/html") {
			serveSpec(w, r)
			return
		}

		specBytes := bytes.TrimSpace(loadAsyncAPISpec(specPath))
		if len(specBytes) == 0 {
			specBytes = []byte("{}")
		}
		filesJSON, _ := json.Marshal(listContractFiles(contractsDir))

		html := strings.Replace(asyncAPIDocsHTMLTemplate, "__ASYNCAPI_SPEC_JSON__", string(specBytes), 1)
		html = strings.Replace(html, "__CONTRACT_FILES_JSON__", string(filesJSON), 1)
		w.Header().Set("Content-Type", "text/html; charset=utf-8")
		w.Header().Set("Cache-Control", "no-store")
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write([]byte(html))
	}

	mux.HandleFunc("GET /docs/ws", serveDocsPage)
	mux.HandleFunc("GET /docs/ws/", serveDocsPage)
	mux.HandleFunc("GET /docs/ws/asyncapi.json", serveSpec)
	mux.HandleFunc("GET /docs/ws/contracts", serveContractsList)
	mux.HandleFunc("GET /docs/ws/contracts/", serveContractsList)
	mux.HandleFunc("GET /docs/ws/contracts/{file}", serveContractFile)
}

func resolveContractsDirs(contractsDir string) []string {
	candidates := make([]string, 0, 3)
	if trimmed := strings.TrimSpace(contractsDir); trimmed != "" {
		candidates = append(candidates, trimmed)
	}
	candidates = append(candidates, filepath.FromSlash("../contracts/realtime"), filepath.FromSlash("docs/contracts"))
	return candidates
}

func listContractFiles(contractsDir string) []string {
	seen := make(map[string]bool)
	for _, dir := range resolveContractsDirs(contractsDir) {
		entries, err := os.ReadDir(dir)
		if err != nil {
			continue
		}
		for _, entry := range entries {
			if entry.IsDir() {
				continue
			}
			name := entry.Name()
			if strings.HasSuffix(name, ".json") || strings.HasSuffix(name, ".ts") {
				seen[name] = true
			}
		}
		if len(seen) > 0 {
			break
		}
	}
	seen["asyncapi.json"] = true
	files := make([]string, 0, len(seen))
	for name := range seen {
		files = append(files, name)
	}
	sort.Strings(files)
	return files
}

func readContractFile(contractsDir, filename string) ([]byte, bool) {
	for _, dir := range resolveContractsDirs(contractsDir) {
		target := filepath.Join(dir, filename)
		if raw, err := os.ReadFile(target); err == nil && len(raw) > 0 {
			return raw, true
		}
	}
	return nil, false
}

func loadAsyncAPISpec(specPath string) []byte {
	if trimmed := strings.TrimSpace(specPath); trimmed != "" {
		if raw, err := os.ReadFile(trimmed); err == nil && len(raw) > 0 {
			return raw
		}
	}
	return docs.AsyncAPISpec
}

func writeJSON(w http.ResponseWriter, status int, body any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(status)
	_ = json.NewEncoder(w).Encode(body)
}

const asyncAPIDocsHTMLTemplate = `<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>WebSocket / AsyncAPI & Contracts Documentation</title>
  <link rel="stylesheet" href="https://unpkg.com/@asyncapi/react-component@1.4.11/styles/default.min.css" />
  <style>
    :root { color-scheme: light dark; }
    body { margin: 0; font-family: system-ui, -apple-system, Segoe UI, Roboto, sans-serif; background: #0f172a; color: #e2e8f0; }
    .topbar { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; justify-content: space-between; padding: 12px 20px; background: #1e293b; border-bottom: 1px solid #334155; }
    .topbar h1 { margin: 0; font-size: 16px; font-weight: 600; }
    .topbar-actions { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
    .btn { display: inline-block; padding: 6px 12px; border-radius: 6px; text-decoration: none; font-size: 13px; font-weight: 500; background: #3b82f6; color: #fff; }
    .btn-secondary { background: #334155; color: #e2e8f0; }
    .contracts-bar { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; padding: 10px 20px; background: #0f172a; border-bottom: 1px solid #334155; font-size: 13px; }
    .contract-chip { padding: 4px 10px; border-radius: 999px; background: #1e293b; border: 1px solid #475569; color: #93c5fd; text-decoration: none; font-family: ui-monospace, SFMono-Regular, Menlo, monospace; font-size: 12px; }
    .contract-chip:hover { background: #334155; }
    #asyncapi-root { background: #ffffff; color: #0f172a; min-height: calc(100vh - 96px); }
    .fallback { max-width: 1120px; margin: 0 auto; padding: 24px; font-family: system-ui, sans-serif; color: #0f172a; }
    .card { border: 1px solid #e2e8f0; border-radius: 8px; padding: 16px; margin-bottom: 16px; background: #f8fafc; }
    .badge { display: inline-block; font-size: 11px; font-weight: 700; padding: 2px 8px; border-radius: 999px; margin-right: 8px; }
    .badge-pub { background: #dbeafe; color: #1d4ed8; }
    .badge-sub { background: #dcfce7; color: #15803d; }
    pre { background: #0f172a; color: #e2e8f0; padding: 12px; border-radius: 6px; overflow: auto; font-size: 12px; }
  </style>
</head>
<body>
  <header class="topbar">
    <h1>Chat Realtime WebSocket — AsyncAPI &amp; Contracts</h1>
    <div class="topbar-actions">
      <a class="btn btn-secondary" href="/docs/api">REST Swagger UI</a>
      <a class="btn btn-secondary" href="/docs/ws/contracts" target="_blank" rel="noopener">contracts/realtime/</a>
      <a class="btn" href="/docs/ws/asyncapi.json" target="_blank" rel="noopener">asyncapi.json</a>
    </div>
  </header>
  <nav id="contracts-bar" class="contracts-bar">
    <span>Generated Contracts:</span>
  </nav>
  <main id="asyncapi-root"></main>
  <script>
    window.__ASYNCAPI_SPEC__ = __ASYNCAPI_SPEC_JSON__;
    window.__CONTRACT_FILES__ = __CONTRACT_FILES_JSON__;
  </script>
  <script src="https://unpkg.com/@asyncapi/react-component@1.4.11/browser/standalone/index.js"></script>
  <script>
    (function () {
      var bar = document.getElementById('contracts-bar');
      (window.__CONTRACT_FILES__ || []).forEach(function (file) {
        var a = document.createElement('a');
        a.className = 'contract-chip';
        a.href = '/docs/ws/contracts/' + encodeURIComponent(file);
        a.target = '_blank';
        a.rel = 'noopener';
        a.textContent = file;
        bar.appendChild(a);
      });

      var root = document.getElementById('asyncapi-root');
      var spec = window.__ASYNCAPI_SPEC__;
      if (window.AsyncApiStandalone && typeof window.AsyncApiStandalone.render === 'function') {
        try {
          window.AsyncApiStandalone.render({
            schema: spec,
            config: { show: { sidebar: true, info: true, servers: true, operations: true, messages: true, schemas: true } }
          }, root);
          return;
        } catch (e) {
          console.warn('AsyncApiStandalone render failed, using built-in viewer:', e);
        }
      }
      var channels = spec.channels || {};
      var html = '<div class="fallback">';
      html += '<h2>' + (spec.info ? spec.info.title : 'AsyncAPI') + ' (v' + (spec.info ? spec.info.version : '') + ')</h2>';
      html += '<p>' + (spec.info ? (spec.info.description || '') : '') + '</p>';
      Object.keys(channels).sort().forEach(function (name) {
        var ch = channels[name];
        html += '<div class="card"><h3><code>' + name + '</code></h3>';
        if (ch.description) html += '<p>' + ch.description + '</p>';
        if (ch.publish) html += '<p><span class="badge badge-pub">PUBLISH</span>' + (ch.publish.summary || '') + '</p>';
        if (ch.subscribe) html += '<p><span class="badge badge-sub">SUBSCRIBE</span>' + (ch.subscribe.summary || '') + '</p>';
        html += '<details><summary>Chi tiết channel JSON</summary><pre>' + JSON.stringify(ch, null, 2) + '</pre></details>';
        html += '</div>';
      });
      html += '<details><summary>Raw Components Schemas</summary><pre>' + JSON.stringify(spec.components || {}, null, 2) + '</pre></details>';
      html += '</div>';
      root.innerHTML = html;
    })();
  </script>
</body>
</html>`
