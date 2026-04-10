# Reliable Webhook Engine

A production-grade **asynchronous webhook dispatcher** built with Java 21 and Spring Boot 4. Designed to reliably deliver HTTP event notifications to external systems with automatic retry logic and failure tracking — a common pattern in banking, payment gateways, and enterprise integrations.

## Overview

In distributed systems, when System A needs to notify System B, network failures can cause event loss. This engine solves that by:

- Accepting events immediately (non-blocking `202 Accepted`)
- Persisting them to a database before any delivery attempt
- Dispatching them asynchronously in the background
- Retrying failed deliveries up to 3 times
- Marking permanently failed events as `DEAD_LETTER` for visibility

## Architecture

```
com.webmasterh256.reliablewebhookengine
├── controller/         # REST endpoints (ingestion + status)
│   └── dto/            # Request records
├── models/             # EventLog entity + EventStatus enum
├── repositories/       # Spring Data JPA interface
├── services/           # Business logic
├── worker/             # @Scheduled background dispatcher
└── config/             # RestClient bean
```

## Event Lifecycle

```
POST /api/events
      │
      ▼
  [PENDING] ──── Worker picks up ────► HTTP call succeeds ──► [DELIVERED]
                                  │
                                  └── HTTP call fails ──► retryCount++
                                                     │
                                             retryCount < 3 ──► [FAILED] (retried next cycle)
                                                     │
                                             retryCount >= 3 ──► [DEAD_LETTER]
```

## Endpoints

| Method | Route                | Description                              |
|--------|----------------------|------------------------------------------|
| `POST` | `/api/events`        | Ingest a new webhook event               |
| `GET`  | `/api/events/status` | View all events and their current status |

### Example Request

```http
POST /api/events
Content-Type: application/json

{
  "payload": "{\"orderId\": 1042, \"status\": \"PAID\"}",
  "targetUrl": "https://your-system.com/webhooks/orders"
}
```

### Example Response

```http
HTTP/1.1 202 Accepted

{
  "id": 1,
  "payload": "{\"orderId\": 1042, \"status\": \"PAID\"}",
  "targetUrl": "https://your-system.com/webhooks/orders",
  "status": "PENDING",
  "retryCount": 0,
  "createdAt": "2026-04-10T14:00:00",
  "lastAttemptAt": null
}
```

## Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Language    | Java 21                           |
| Framework   | Spring Boot 4                     |
| Persistence | Spring Data JPA + MySQL 9         |
| HTTP Client | Spring `RestClient` (Framework 7) |
| Scheduling  | Spring `@Scheduled`               |
| Build       | Maven                             |
| Utilities   | Lombok                            |

## Running Locally

**Prerequisites:** Java 21, Maven, MySQL 9

```bash
# 1. Create the database
mysql -u root -p -e "CREATE DATABASE webhook_engine;"

# 2. Configure credentials
# Edit src/main/resources/application.properties

# 3. Run
./mvnw spring-boot:run
```

## Configuration

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/webhook_engine
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

## Key Design Decisions

**Why `202 Accepted` instead of `200 OK`?**
The event is received but not yet delivered. `202` is the semantically correct status for async operations.

**Why filter `retryCount < 3` in the repository query?**
Prevents the worker from ever loading `DEAD_LETTER` events into memory — the filtering happens at the database level, not application level.

**Why `lastAttemptAt` separate from `createdAt`?**
Enables future backoff strategies: you can filter events that failed *at least N minutes ago*, implementing exponential backoff without changing the worker logic.

## Author

**webmasterh256** — [@webmasterh256](https://github.com/webmasterh256)

ps: Comecei a fazer o README.md em inglês para alcançar um público mais amplo, mas posso traduzir para português se preferir!