FROM golang:1.26-alpine AS builder
WORKDIR /app

# Cài chứng chỉ SSL gốc (cần thiết nếu sau này gọi HTTPS/TLS)
RUN apk add --no-cache ca-certificates tzdata

COPY go.mod go.sum ./
RUN go mod download

COPY . .
RUN go run ./cmd/contract-gen -out docs/asyncapi.json -contracts-dir docs/contracts -presence-out ""
RUN CGO_ENABLED=0 GOOS=linux go build -ldflags="-s -w" -o /app/realtime-gateway ./cmd/server

FROM alpine:3.20
WORKDIR /app

COPY --from=builder /etc/ssl/certs/ca-certificates.crt /etc/ssl/certs/
COPY --from=builder /usr/share/zoneinfo /usr/share/zoneinfo
COPY --from=builder /app/realtime-gateway /app/realtime-gateway
COPY --from=builder /app/docs/asyncapi.json /app/docs/asyncapi.json
COPY --from=builder /app/docs/contracts /app/docs/contracts

EXPOSE 8081
ENTRYPOINT ["/app/realtime-gateway"]
