APP_NAME := realtime-gateway
MAIN_PKG := ./cmd/server
CONTRACT_GEN_PKG := ./cmd/contract-gen

.PHONY: run build test tidy contracts-gen

run:
	go run $(MAIN_PKG)

build:
	CGO_ENABLED=0 go build -ldflags="-s -w" -o bin/$(APP_NAME) $(MAIN_PKG)

test:
	go test -v -race ./...

tidy:
	go mod tidy

contracts-gen:
	go run $(CONTRACT_GEN_PKG) -out docs/asyncapi.json,../contracts/realtime/asyncapi.json -contracts-dir ../contracts/realtime,docs/contracts -presence-out ../contracts/presence/presence-event.json
	go run github.com/gzuidhof/tygo@v0.2.21 generate --config tygo.yaml
	cp ../contracts/realtime/realtime-events.ts docs/contracts/realtime-events.ts 2>/dev/null || copy ..\contracts\realtime\realtime-events.ts docs\contracts\realtime-events.ts
