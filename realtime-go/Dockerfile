# syntax=docker/dockerfile:1

FROM golang:1.23-alpine AS builder
WORKDIR /app

RUN apk add --no-cache ca-certificates git

COPY go.mod ./
COPY . .
RUN go mod tidy && CGO_ENABLED=0 GOOS=linux GOARCH=amd64 go build -ldflags="-s -w" -o /realtime-gateway ./cmd/server

FROM alpine:3.20
WORKDIR /app

RUN apk add --no-cache ca-certificates && adduser -D -H appuser
COPY --from=builder /realtime-gateway /app/realtime-gateway

# Giá trị mặc định đặc thù khi chạy trong Docker (các biến còn lại dùng default trong config.go hoặc .env)
ENV TZ=Asia/Ho_Chi_Minh \
    REDIS_ADDR=redis:6379

USER appuser
EXPOSE 8081
ENTRYPOINT ["/app/realtime-gateway"]
