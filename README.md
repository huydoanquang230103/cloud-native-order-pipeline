# Cloud-Native Order Pipeline (Java Spring Boot + Kafka + Redis + Postgres + K8s + LocalStack)

Dự án lab thực hành 5 ngày củng cố **Kafka, Redis, PostgreSQL, React (No-Vibe), Kubernetes (Kind), và AWS LocalStack**.

## Kiến trúc tổng quan

```
React UI (Vite + TS)
   │  POST /api/orders (multipart: customerName, amount, file)
   ▼
order-service (Spring Boot 4.2.0, Java 25, :8081)
   ├──► PostgreSQL (orders_db)
   ├──► LocalStack S3 (order-attachments)
   ├──► Redis (order:status:{id})
   └──► Kafka topic: order.created (key = orderId)
             │
             ▼
worker-service (Spring Boot 4.2.0, Java 25, :8082)
   ├──► Redis Idempotency Guard (idempotency:order:{eventId}, TTL 24h)
   ├──► PostgreSQL + Redis (PENDING -> PROCESSING -> COMPLETED)
   └──► Retry (2x, 1s) -> order.created.DLT -> FAILED
```

## Chạy nhanh (Local Docker Compose)

```powershell
# 1. Bật hạ tầng (Postgres, Redis, Kafka KRaft, LocalStack)
.\scripts\up-compose.ps1

# 2. Chạy order-service (terminal 1)
mvn -f .\services\order-service\pom.xml spring-boot:run

# 3. Chạy worker-service (terminal 2)
mvn -f .\services\worker-service\pom.xml spring-boot:run
```

## Dọn dẹp tài nguyên sau khi test

```powershell
.\scripts\teardown.ps1
```
