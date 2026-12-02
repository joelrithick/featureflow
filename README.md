# FeatureFlow

**Feature Flag and Progressive Delivery Platform**

BITS Pilani WILP | M.Tech Software Engineering | Scalable Services | Assignment-2

---

## Overview

FeatureFlow is a microservices-based feature flag management platform that demonstrates loose coupling, database-per-service, asynchronous messaging, and circuit breaker resilience patterns.

## Architecture

```
                        ┌─────────────────────────────────────────────────────┐
                        │                   React Frontend                    │
                        │              (Vite + Tailwind CSS)                  │
                        └──────────────────────┬──────────────────────────────┘
                                               │ HTTP
                        ┌──────────────────────▼──────────────────────────────┐
                        │              NGINX API Gateway :80                  │
                        │         Rate limit: 10r/s, burst=20                 │
                        └────┬──────────────┬───────────────┬────────────┬────┘
                             │              │               │            │
                   /api/flags│  /api/rollout│ /api/analytics│  /api/notif│
                             ▼              ▼               ▼            ▼
                    ┌──────────────┐ ┌──────────────┐ ┌──────────┐ ┌──────────────┐
                    │ flag-service │ │rollout-service│ │analytics │ │notification  │
                    │    :8081     │ │    :8082      │ │ service  │ │  service     │
                    │  (CRUD API)  │ │ (SHA-256      │ │  :8083   │ │   :8084      │
                    │             │◄┤  bucketing +  │ │(MongoDB) │ │(PostgreSQL)  │
                    │             │ │  Resilience4j)│ │          │ │              │
                    └──────┬───────┘ └──────┬────────┘ └────┬─────┘ └──────┬───────┘
                           │               │               │              │
                    ┌──────▼───────┐       │               │              │
                    │  PostgreSQL  │       │               │              │
                    │  (flag_db)   │       │               │              │
                    └──────────────┘  ┌────▼────────────┐  │              │
                                      │  PostgreSQL      │  │              │
                                      │  (rollout_db)    │  │              │
                                      └─────────────────┘  │              │
                                                            │              │
                        ┌───────────────────────────────────▼──────────────▼─────┐
                        │              RabbitMQ  :5672                            │
                        │    Exchange: featureflow.events (topic)                 │
                        │    DLX: featureflow.events.dlx                         │
                        │                                                         │
                        │  flag.created ──► analytics + notification              │
                        │  flag.updated ──► analytics + notification              │
                        │  flag.enabled ──► analytics + notification              │
                        │  flag.disabled ──► analytics + notification             │
                        │  flag.evaluated ──► analytics                           │
                        └─────────────────────────────────────────────────────────┘
```

## Services

| Service | Port | Database | Responsibility |
|---------|------|----------|----------------|
| flag-service | 8081 | PostgreSQL | CRUD for feature flags, publishes events |
| rollout-service | 8082 | PostgreSQL | Evaluates flags per user via SHA-256 bucketing, circuit breaker |
| analytics-service | 8083 | MongoDB | Consumes events, tracks evaluation stats |
| notification-service | 8084 | PostgreSQL | Consumes events, stores notifications |
| gateway (NGINX) | 80 | — | Rate limiting, reverse proxy |

## Tech Stack

- **Language / Runtime:** Java 21, Spring Boot 3.3.4, Maven
- **Databases:** PostgreSQL 16 (flag, rollout, notification), MongoDB 7 (analytics)
- **Messaging:** RabbitMQ 3 — topic exchange, dead-letter queues
- **Resilience:** Resilience4j circuit breaker (sliding window, 50% threshold, 10s wait)
- **Gateway:** NGINX (rate limiting 10r/s, burst 20)
- **Frontend:** React 18, Vite, Tailwind CSS v3, Recharts, Lucide
- **Containers:** Docker, Docker Compose
- **Orchestration:** Kubernetes (11 manifests, 33 resources)

## Quick Start

### Docker Compose (recommended)

```bash
git clone https://github.com/joelrithick/featureflow.git
cd featureflow
docker compose up -d
```

Then open http://localhost (API gateway) or http://localhost:15672 (RabbitMQ UI).

### Frontend dev server

```bash
cd frontend
npm install
npm run dev
# Open http://localhost:5173
```

### Kubernetes

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/secrets.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/
```

## API Reference

### Flag Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/flags | List all flags |
| POST | /api/flags | Create flag |
| GET | /api/flags/{key} | Get flag by key |
| PUT | /api/flags/{key} | Update flag |
| PATCH | /api/flags/{key}/toggle | Toggle enabled state |
| DELETE | /api/flags/{key} | Delete flag |

### Rollout Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/rollout/evaluate | Evaluate flag for a user |

```json
{ "flagKey": "dark-mode", "userId": "user-123" }
```

### Analytics Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/analytics/summary | Total evaluations + events |
| GET | /api/analytics/flags | Per-flag stats |
| GET | /api/analytics/flags/{key} | Stats for one flag |
| GET | /api/analytics/top?limit=5 | Top flags by evaluation count |

### Notification Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/notifications | All notifications |
| GET | /api/notifications/unread | Unread notifications |
| GET | /api/notifications/summary | Count summary |
| PATCH | /api/notifications/{id}/read | Mark one read |
| PATCH | /api/notifications/read-all | Mark all read |

## Key Design Decisions

**SHA-256 deterministic bucketing** — `hash(flagKey + ":" + userId) % 100 < rolloutPercentage` ensures the same user always gets the same result for a given flag and rollout percentage.

**Database-per-service** — each service owns its data store; no shared database, no cross-service joins.

**Async event propagation** — flag changes are published to RabbitMQ; analytics and notification services consume independently with no synchronous coupling to flag-service.

**Circuit breaker** — rollout-service wraps its flag-service HTTP call in a Resilience4j circuit breaker. When flag-service is down, it returns `enabled: false` gracefully instead of cascading failure.

## Project Structure

```
featureflow/
├── flag-service/          Java 21 / Spring Boot — flag CRUD
├── rollout-service/       Java 21 / Spring Boot — evaluation + circuit breaker
├── analytics-service/     Java 21 / Spring Boot — MongoDB analytics
├── notification-service/  Java 21 / Spring Boot — PostgreSQL notifications
├── frontend/              React + Vite + Tailwind
├── gateway/               nginx.conf
├── k8s/                   11 Kubernetes manifests
├── docs/                  Phase reports and demos
└── docker-compose.yml
```

## GitHub

https://github.com/joelrithick/featureflow

## Docker Hub

Images: `joelrithick/featureflow-{flag,rollout,analytics,notification}-service:1.0.0`
