# FeatureFlow

**Feature Flag and Progressive Delivery Platform**

BITS Pilani WILP | M.Tech Software Engineering | Scalable Services | Assignment-2

---

## Overview

FeatureFlow is a microservices-based feature flag platform that allows teams to control feature releases without redeploying applications.

## Architecture

| Service | Port | Technology | Database |
|---|---|---|---|
| flag-service | 8081 | Java 21 + Spring Boot | PostgreSQL |
| rollout-service | 8082 | Java 21 + Spring Boot | PostgreSQL |
| analytics-service | 8083 | Java 21 + Spring Boot | MongoDB |
| notification-service | 8084 | Java 21 + Spring Boot | PostgreSQL |
| frontend | 3000 | React + Vite | — |
| gateway | 80 | NGINX | — |

## Quick Start

```bash
cp .env.example .env
docker compose up --build
```

Open `http://localhost` for the dashboard.

## Development Status

- [x] Phase 1: Project initialization
- [ ] Phase 2: Flag Service
- [ ] Phase 3: Rollout Service
- [ ] Phase 4: RabbitMQ Integration
- [ ] Phase 5: Analytics Service
- [ ] Phase 6: Notification Service
- [ ] Phase 7: Circuit Breaker
- [ ] Phase 8: Frontend
- [ ] Phase 9: Docker
- [ ] Phase 10: Docker Hub
- [ ] Phase 11: Kubernetes
- [ ] Phase 12: Failure Testing
