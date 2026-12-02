FROM golang:1.23-alpine AS builder
WORKDIR /app

# Cài chứng chỉ SSL gốc (cần thiết nếu sau này gọi HTTPS/TLS)
RUN apk add --no-cache ca-certificates tzdata

COPY go.mod go.sum ./
RUN go mod download

COPY . .
RUN CGO_ENABLED=0 GOOS=linux go build -ldflags="-s -w" -o /app/realtime-gateway ./cmd/server

FROM alpine:3.20
WORKDIR /app

COPY --from=builder /etc/ssl/certs/ca-certificates.crt /etc/ssl/certs/
COPY --from=builder /usr/share/zoneinfo /usr/share/zoneinfo
COPY --from=builder /app/realtime-gateway /app/realtime-gateway

EXPOSE 8081
ENTRYPOINT ["/app/realtime-gateway"]
