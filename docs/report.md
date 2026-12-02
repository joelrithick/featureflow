# FeatureFlow — Technical Report

**BITS Pilani WILP | M.Tech Software Engineering**  
**Scalable Services | Assignment-2**  
**Submitted by:** Joel Rithick  
**Date:** December 2026

---

## Table of Contents

1. Introduction
2. Problem Statement and Motivation
3. System Architecture
4. Microservice Design
5. Database Design
6. Asynchronous Messaging (RabbitMQ)
7. Resilience Patterns
8. API Gateway (NGINX)
9. Containerization and Orchestration
10. Frontend
11. Failure Testing and Demos
12. Scalability Considerations
13. Conclusion

---

## 1. Introduction

FeatureFlow is a feature flag and progressive delivery platform built as a demonstration of microservices architecture principles. The system allows engineering teams to manage feature flags, evaluate them per user using deterministic bucketing, track analytics, and receive notifications when flags change.

The platform is built using four independent Java 21 / Spring Boot 3 microservices, each owning its own database, communicating asynchronously through RabbitMQ, and fronted by an NGINX API gateway with rate limiting. A React frontend provides a dark-mode dashboard for managing flags and observing system state.

---

## 2. Problem Statement and Motivation

Traditional monolithic applications deploy all features at once, risking instability and making rollbacks difficult. Feature flags solve this by decoupling deployment from release — code ships dark, then features are enabled per-user gradually.

A feature flag system must be:
- **Highly available** — flag evaluation must degrade gracefully if one service is down
- **Loosely coupled** — analytics and notifications must not block flag evaluation
- **Scalable** — evaluation is a hot path; it must handle high read throughput
- **Observable** — teams need visibility into flag state and evaluation counts

These requirements map directly to the microservices principles of database-per-service, async messaging, and circuit breakers.

---

## 3. System Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     React Frontend                          │
│                 (Vite + Tailwind CSS)                       │
└──────────────────────────┬──────────────────────────────────┘
                           │ HTTP
┌──────────────────────────▼──────────────────────────────────┐
│                 NGINX API Gateway :80                       │
│            Rate limit: 10r/s, burst=20                      │
└────┬─────────────────┬───────────────┬──────────────┬───────┘
     │                 │               │              │
  :8081             :8082           :8083          :8084
     │                 │               │              │
┌────▼────┐      ┌─────▼────┐   ┌─────▼────┐  ┌─────▼─────┐
│  flag   │◄─────│ rollout  │   │analytics │  │notification│
│ service │  CB  │ service  │   │ service  │  │  service   │
└────┬────┘      └─────┬────┘   └─────┬────┘  └─────┬─────┘
     │                 │               │              │
┌────▼────┐      ┌─────▼────┐   ┌─────▼────┐  ┌─────▼─────┐
│Postgres │      │Postgres  │   │ MongoDB  │  │ Postgres  │
│(flag_db)│      │(rollout) │   │(analytics│  │(notif_db) │
└─────────┘      └──────────┘   └──────────┘  └───────────┘
                      │               ▲              ▲
                      │   RabbitMQ    │              │
                      └──────────────►──────────────►
                         featureflow.events (topic exchange)
```

### Component Inventory

| Component | Technology | Role |
|-----------|-----------|------|
| flag-service | Spring Boot 3.3.4, PostgreSQL | Feature flag CRUD, event publisher |
| rollout-service | Spring Boot 3.3.4, PostgreSQL, Resilience4j | User evaluation, SHA-256 bucketing |
| analytics-service | Spring Boot 3.3.4, MongoDB | Event consumer, evaluation stats |
| notification-service | Spring Boot 3.3.4, PostgreSQL | Event consumer, notification store |
| NGINX gateway | nginx:alpine | Reverse proxy, rate limiting |
| RabbitMQ | rabbitmq:3-management | Topic exchange, DLQ |
| Frontend | React 18, Vite, Tailwind CSS | Management dashboard |

---

## 4. Microservice Design

### 4.1 flag-service (Port 8081)

The flag-service is the system of record for feature flags. It exposes a RESTful CRUD API and publishes events to RabbitMQ on every state change.

**Endpoints:**

| Method | Path | Description |
|--------|------|-------------|
| GET | /api/flags | List all flags |
| POST | /api/flags | Create a flag |
| GET | /api/flags/{key} | Get flag by key |
| PUT | /api/flags/{key} | Update flag |
| PATCH | /api/flags/{key}/toggle | Toggle enabled/disabled |
| DELETE | /api/flags/{key} | Delete flag |

**Flag model:**

```json
{
  "id": 1,
  "flagKey": "dark-mode",
  "name": "Dark Mode",
  "description": "Enable dark theme for users",
  "enabled": true,
  "rolloutPercentage": 50,
  "createdAt": "2026-12-02T04:56:17Z",
  "updatedAt": "2026-12-02T04:56:17Z"
}
```

**Event publishing:** On every mutation (create, update, toggle), the service publishes to the `featureflow.events` topic exchange with routing keys `flag.created`, `flag.updated`, `flag.enabled`, or `flag.disabled`.

### 4.2 rollout-service (Port 8082)

The rollout-service evaluates whether a given user should see a feature flag. It calls flag-service synchronously (protected by a Resilience4j circuit breaker) and uses SHA-256 deterministic bucketing to decide.

**Endpoint:**

```
POST /api/rollout/evaluate
{ "flagKey": "dark-mode", "userId": "user-123" }
```

**Response:**

```json
{
  "flagKey": "dark-mode",
  "userId": "user-123",
  "enabled": true,
  "reason": "IN_ROLLOUT",
  "circuitBreakerState": "CLOSED"
}
```

**Reason codes:**

| Reason | Meaning |
|--------|---------|
| FLAG_SERVICE_UNAVAILABLE | flag-service is down or circuit is open |
| FLAG_DISABLED | flag exists but is disabled |
| FULL_ROLLOUT | rolloutPercentage is 100 |
| IN_ROLLOUT | user hash falls within rollout percentage |
| NOT_IN_ROLLOUT | user hash falls outside rollout percentage |

### 4.3 analytics-service (Port 8083)

The analytics-service consumes all events from RabbitMQ and stores them in MongoDB. It exposes read-only endpoints for dashboards and reports.

**Collections:**
- `flag_events` — one document per flag lifecycle event (created/updated/enabled/disabled)
- `evaluations` — one document per evaluation (flagKey, userId, result, timestamp)

**Endpoints:**

| Path | Description |
|------|-------------|
| GET /api/analytics/summary | Total evaluations + events in last 24h |
| GET /api/analytics/flags | Per-flag evaluation counts |
| GET /api/analytics/flags/{key} | Stats for a specific flag |
| GET /api/analytics/top?limit=N | Top N most-evaluated flags |

### 4.4 notification-service (Port 8084)

The notification-service consumes flag lifecycle events (not evaluations) and stores structured notifications in PostgreSQL. It tracks read/unread state per notification.

**Endpoints:**

| Path | Description |
|------|-------------|
| GET /api/notifications | All notifications (newest first) |
| GET /api/notifications/unread | Only unread |
| GET /api/notifications/summary | Count of total + unread |
| PATCH /api/notifications/{id}/read | Mark one read |
| PATCH /api/notifications/read-all | Mark all read |

**Notification model:**

```json
{
  "id": 1,
  "flagKey": "dark-mode",
  "eventType": "flag.enabled",
  "title": "Flag Enabled: dark-mode",
  "message": "Feature flag dark-mode has been enabled",
  "severity": "INFO",
  "read": false,
  "createdAt": "2026-12-02T05:00:00Z"
}
```

---

## 5. Database Design

Each service owns its own schema. No service reads from another service's database — this is the database-per-service pattern that enables independent deployment and scaling.

### flag-service — PostgreSQL

```sql
CREATE TABLE feature_flags (
    id                  BIGSERIAL PRIMARY KEY,
    flag_key            VARCHAR(255) UNIQUE NOT NULL,
    name                VARCHAR(255) NOT NULL,
    description         TEXT,
    enabled             BOOLEAN DEFAULT FALSE,
    rollout_percentage  INTEGER DEFAULT 0,
    created_at          TIMESTAMP,
    updated_at          TIMESTAMP
);
```

### rollout-service — PostgreSQL

```sql
CREATE TABLE rollout_evaluations (
    id          BIGSERIAL PRIMARY KEY,
    flag_key    VARCHAR(255),
    user_id     VARCHAR(255),
    result      BOOLEAN,
    reason      VARCHAR(100),
    evaluated_at TIMESTAMP
);
```

### notification-service — PostgreSQL

```sql
CREATE TABLE notifications (
    id          BIGSERIAL PRIMARY KEY,
    flag_key    VARCHAR(255),
    event_type  VARCHAR(100),
    title       VARCHAR(500),
    message     TEXT,
    severity    VARCHAR(50),
    read        BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP
);
```

### analytics-service — MongoDB

MongoDB was chosen for analytics because event documents have variable shapes and analytics queries are read-heavy aggregations that benefit from MongoDB's flexible schema and aggregation pipeline.

**Collections:**
- `flag_events` — `{ flagKey, eventType, flagName, timestamp }`
- `evaluations` — `{ flagKey, userId, result, reason, timestamp }`

---

## 6. Asynchronous Messaging (RabbitMQ)

### Exchange Design

```
Exchange: featureflow.events
Type: topic
Durable: true

Bindings:
  flag.created  → featureflow.flag.events.queue (analytics + notifications)
  flag.updated  → featureflow.flag.events.queue
  flag.enabled  → featureflow.flag.events.queue
  flag.disabled → featureflow.flag.events.queue
  flag.evaluated → featureflow.evaluation.events.queue (analytics only)
```

### Dead Letter Exchange

```
DLX: featureflow.events.dlx
DLQ: featureflow.flag.events.dlq
     featureflow.evaluation.events.dlq
```

Messages that fail processing (exception thrown, max retries exceeded) are routed to the DLQ, keeping the main queue healthy.

### Event Flow

```
flag-service
    │  POST /api/flags/{key}/toggle
    │
    ├─► publish: flag.enabled / flag.disabled
    │
    │   RabbitMQ featureflow.events
    │        │
    │        ├──► analytics-service (consumes flag.*)
    │        │         stores to MongoDB flag_events
    │        │
    │        └──► notification-service (consumes flag.*)
    │                  stores to PostgreSQL notifications

rollout-service
    │  POST /api/rollout/evaluate
    │
    ├─► publish: flag.evaluated
    │
    │   RabbitMQ featureflow.events
    │        │
    │        └──► analytics-service (consumes flag.evaluated)
    │                  stores to MongoDB evaluations
```

### Why Async Messaging?

Synchronous alternatives (REST callback, polling) would create tight coupling: if notification-service is slow, flag CRUD would slow down. With RabbitMQ, flag-service fires and forgets. Consumers can lag, restart, or scale independently.

---

## 7. Resilience Patterns

### 7.1 Circuit Breaker (Resilience4j)

The rollout-service calls flag-service synchronously to fetch flag metadata before evaluation. If flag-service goes down, without a circuit breaker, every evaluation request would wait for a timeout before failing.

**Configuration:**

```yaml
resilience4j:
  circuitbreaker:
    instances:
      flagService:
        sliding-window-size: 10
        minimum-number-of-calls: 5
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10s
        permitted-number-of-calls-in-half-open-state: 3
        automatic-transition-from-open-to-half-open-enabled: true
```

**State machine:**

```
           ≥50% failures              10s elapsed
  CLOSED ──────────────► OPEN ──────────────► HALF_OPEN
    ▲                                              │
    │          3 probes succeed                    │
    └──────────────────────────────────────────────┘
```

**Fallback behavior:** When circuit is OPEN, `flagServiceClient.getFlag()` returns `null`. The service returns:

```json
{
  "enabled": false,
  "reason": "FLAG_SERVICE_UNAVAILABLE",
  "circuitBreakerState": "OPEN"
}
```

This is graceful degradation — the system stays responsive and defaults to safe behavior (feature off).

### 7.2 Rate Limiting (NGINX)

```nginx
limit_req_zone $binary_remote_addr zone=api_limit:10m rate=10r/s;
limit_req zone=api_limit burst=20 nodelay;
```

- Each IP is allowed 10 requests/second sustained
- Burst of 20 additional requests is allowed without delay
- Requests beyond burst return `503 Service Unavailable`

This protects backend services from traffic spikes without requiring any application-level changes.

### 7.3 Dead Letter Queues

Each queue is configured with a DLX. Failed messages are moved to the DLQ rather than blocking queue processing. Operations can inspect the DLQ to replay or investigate failed events.

---

## 8. API Gateway (NGINX)

The NGINX gateway is the single entry point for all API traffic. It provides:

1. **Unified routing** — `/api/flags`, `/api/rollout`, `/api/analytics`, `/api/notifications` routed to respective upstream services
2. **Rate limiting** — 10r/s per IP with burst=20
3. **Health check** — `GET /health` returns gateway status without touching any service
4. **Swagger passthrough** — `/flag-service/swagger-ui` etc. proxy to individual service Swagger UIs
5. **Header forwarding** — `X-Real-IP`, `X-Forwarded-For` passed through for tracing

**Upstream configuration:**

```nginx
upstream flag_service    { server flag-service:8081; }
upstream rollout_service { server rollout-service:8082; }
upstream analytics_service  { server analytics-service:8083; }
upstream notification_service { server notification-service:8084; }
```

Service discovery uses Docker/Kubernetes DNS names — no hardcoded IPs.

---

## 9. Containerization and Orchestration

### Docker Multi-Stage Build

Each service uses a two-stage Docker build to minimize image size:

```dockerfile
# Stage 1: Build
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
```

The JRE-only runtime image is significantly smaller than a JDK image.

### Docker Compose

The `docker-compose.yml` defines 10 services:

| Service | Image | Health Check |
|---------|-------|-------------|
| flag-db | postgres:16-alpine | pg_isready |
| rollout-db | postgres:16-alpine | pg_isready |
| notification-db | postgres:16-alpine | pg_isready |
| mongodb | mongo:7-jammy | mongosh ping |
| rabbitmq | rabbitmq:3-management-alpine | rabbitmq-diagnostics ping |
| flag-service | joelrithick/featureflow-flag-service:1.0.0 | wget /health |
| rollout-service | joelrithick/featureflow-rollout-service:1.0.0 | wget /health |
| analytics-service | joelrithick/featureflow-analytics-service:1.0.0 | wget /health |
| notification-service | joelrithick/featureflow-notification-service:1.0.0 | wget /health |
| gateway | nginx:alpine | — |

Startup order is enforced with `depends_on: condition: service_healthy` — services only start once their dependencies are healthy.

### Kubernetes

11 manifests covering 33 resources are provided in the `k8s/` directory:

| File | Resources |
|------|-----------|
| namespace.yaml | Namespace: featureflow |
| secrets.yaml | DB passwords, RabbitMQ credentials |
| configmap.yaml | Service URLs, DB names |
| postgres.yaml | 3× StatefulSet + Service (flag, rollout, notification DBs) |
| mongodb.yaml | StatefulSet + Service |
| rabbitmq.yaml | Deployment + Service |
| flag-service.yaml | Deployment + Service |
| rollout-service.yaml | Deployment + Service |
| analytics-service.yaml | Deployment + Service |
| notification-service.yaml | Deployment + Service |
| gateway.yaml | Deployment + Service (LoadBalancer) |

All service references use Kubernetes DNS (`http://flag-service:8081`) for service discovery — no hardcoded IPs.

---

## 10. Frontend

The React frontend provides a dark-mode dashboard for managing flags and observing system state.

**Pages:**

| Page | Route | Description |
|------|-------|-------------|
| Dashboard | / | Summary stats: flag count, evaluations, events, notifications |
| Flags | /flags | CRUD table, toggle, create/edit dialog |
| Rollout | /rollout | Evaluate a flag for any userId, see reason + bucket state |
| Analytics | /analytics | Recharts bar chart of top flags, per-flag stats table |
| Notifications | /notifications | Event feed, read/unread filter, mark read |

**Tech stack:** React 18, Vite, Tailwind CSS v3, React Router, Axios, Recharts, Lucide Icons.

**Design system:** Dark palette — `#0a0f1a` background, `#161d2e` cards, `#1e2a42` borders, indigo-600 accent.

---

## 11. Failure Testing and Demos

### Circuit Breaker Demo

The full state transition was demonstrated live:

**Step 1 — CLOSED (normal):**
```bash
curl -s http://localhost/api/rollout/evaluate \
  -d '{"flagKey":"dark-mode","userId":"user-001"}'
# → { "circuitBreakerState": "CLOSED", "reason": "NOT_IN_ROLLOUT" }
```

**Step 2 — Inject failure:**
```bash
docker stop featureflow-flag-service-1
```

**Step 3 — OPEN after 5 failures (50% of 10-call sliding window):**
```
Request 1–5: CLOSED, FLAG_SERVICE_UNAVAILABLE
Request 6:   OPEN,   FLAG_SERVICE_UNAVAILABLE  ← circuit trips
```

**Step 4 — OPEN state short-circuits instantly:**
```
Request 7–9: OPEN, FLAG_SERVICE_UNAVAILABLE (no HTTP call made)
```

**Step 5 — Self-healing (restart service, 10s wait):**
```bash
docker start featureflow-flag-service-1
# After 10s, circuit transitions to HALF_OPEN automatically
```

**Step 6 — HALF_OPEN → CLOSED:**
```
Request 10: HALF_OPEN, IN_ROLLOUT
Request 11: HALF_OPEN, IN_ROLLOUT
Request 12: HALF_OPEN, NOT_IN_ROLLOUT
Request 13: CLOSED,    NOT_IN_ROLLOUT  ← circuit recovers
```

All 3 state transitions (CLOSED→OPEN→HALF_OPEN→CLOSED) confirmed without any manual intervention.

### Rate Limiter Demo

```bash
for i in $(seq 1 30); do
  curl -s -o /dev/null -w "%{http_code} " http://localhost/api/flags &
done; wait
```

```
200 200 200 200 200 200 200 200 200 200 200 200 200 200 200 200 200 503 200 200 200 503 503 200 503 503 503 503 503 503
```

Requests beyond the burst=20 limit returned 503 as expected.

---

## 12. Scalability Considerations

### Horizontal Scaling

Each microservice is stateless (no in-memory session state). Any service can be scaled horizontally:

```bash
docker compose up --scale flag-service=3
```

RabbitMQ consumers compete on the same queue — adding replicas of analytics-service or notification-service increases consumer throughput automatically.

### Database Scaling

- PostgreSQL services can be scaled using read replicas for read-heavy workloads
- MongoDB supports sharding for the evaluations collection (high-volume writes)
- Each database is independent — scaling one does not impact others

### Evaluation Performance

The rollout evaluation path is:
1. NGINX → rollout-service (network hop)
2. rollout-service → flag-service (network hop, via circuit breaker)
3. SHA-256 hash computation (CPU, microseconds)
4. RabbitMQ publish (async, non-blocking)

The flag data could be cached in rollout-service (e.g., Caffeine cache with TTL=30s) to eliminate the flag-service call on the hot path. This would also make the circuit breaker less critical since the cache absorbs flag-service outages for the TTL duration.

### Kubernetes Autoscaling

HorizontalPodAutoscaler can be added to scale services based on CPU/memory:

```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: rollout-service-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: rollout-service
  minReplicas: 2
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
```

---

## 13. Conclusion

FeatureFlow demonstrates the core principles of scalable microservices architecture:

| Principle | Implementation |
|-----------|---------------|
| **Loose coupling** | Services communicate via RabbitMQ, not direct calls |
| **Database-per-service** | 4 independent databases (3 PostgreSQL + 1 MongoDB) |
| **Failure isolation** | Resilience4j circuit breaker prevents cascade failures |
| **Independent deployability** | Each service has its own Docker image and Kubernetes manifest |
| **Observability** | Health endpoints, circuit breaker state in API responses, analytics dashboard |
| **Traffic management** | NGINX rate limiting, burst handling |
| **Service discovery** | Docker/Kubernetes DNS, no hardcoded IPs |

The system was built in phases from service skeletons through to a running Kubernetes-ready stack with a frontend dashboard. All failure scenarios were demonstrated live with the circuit breaker cycling through CLOSED → OPEN → HALF_OPEN → CLOSED states.

**Live stats at time of submission:**
- 5 feature flags in production
- 86 evaluations tracked in MongoDB
- 6 notifications stored across flag lifecycle events
- All 10 Docker containers healthy

---

*Report generated: December 2026*  
*GitHub: https://github.com/joelrithick/featureflow*  
*Docker Hub: joelrithick/featureflow-{service}:1.0.0*
