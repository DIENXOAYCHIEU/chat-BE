APP_NAME := realtime-gateway
MAIN_PKG := ./cmd/server

.PHONY: run build test tidy

run:
	go run $(MAIN_PKG)

build:
	CGO_ENABLED=0 go build -ldflags="-s -w" -o bin/$(APP_NAME) $(MAIN_PKG)

test:
	go test -v -race ./...

tidy:
	go mod tidy
