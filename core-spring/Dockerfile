FROM maven:3.9.11-eclipse-temurin-25 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

RUN apk add --no-cache tzdata && mkdir -p /app/uploads

COPY --from=builder /app/target/*.jar app.jar

# Chỉ giữ các giá trị mặc định đặc thù khi chạy trong Docker (có thể ghi đè qua .env)
ENV TZ=Asia/Ho_Chi_Minh \
    DB_HOST=mysql \
    DB_NAME=chat_db \
    REDIS_HOST=redis \
    APP_REALTIME_SPRING_WS_ENABLED=false \
    APP_REALTIME_GO_BROKER_ENABLED=true

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
