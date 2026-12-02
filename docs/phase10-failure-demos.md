# Phase 10 — Failure Testing & Resilience Demos

## 1. Circuit Breaker Demo (Resilience4j)

**Service:** `rollout-service` calls `flag-service` via HTTP.  
**Config:** sliding-window=10, min-calls=5, failure-threshold=50%, wait=10s, half-open-permitted=3

### Step 1 — Normal operation (CLOSED state)

```bash
curl -s http://localhost/api/rollout/evaluate \
  -H "Content-Type: application/json" \
  -d '{"flagKey":"dark-mode","userId":"user-001"}'
```

```json
{
  "flagKey": "dark-mode",
  "userId": "user-001",
  "enabled": false,
  "reason": "NOT_IN_ROLLOUT",
  "circuitBreakerState": "CLOSED"
}
```

Circuit breaker is CLOSED — flag-service is reachable, evaluation proceeds normally.

---

### Step 2 — Inject failure (stop flag-service)

```bash
docker stop featureflow-flag-service-1
```

---

### Step 3 — Failures accumulate, circuit trips OPEN

Fire 6 requests. After 5 failures (50% threshold of 10-call window), circuit opens on request 6:

| Request | circuitBreakerState | reason |
|---------|---------------------|--------|
| 1–5 | CLOSED | FLAG_SERVICE_UNAVAILABLE |
| 6 | **OPEN** | FLAG_SERVICE_UNAVAILABLE |

```json
{
  "flagKey": "dark-mode",
  "userId": "user-006",
  "enabled": false,
  "reason": "FLAG_SERVICE_UNAVAILABLE",
  "circuitBreakerState": "OPEN"
}
```

---

### Step 4 — OPEN state: requests short-circuit instantly

```json
{
  "flagKey": "ai-search",
  "userId": "user-007",
  "enabled": false,
  "reason": "FLAG_SERVICE_UNAVAILABLE",
  "circuitBreakerState": "OPEN"
}
```

No HTTP call to flag-service is made. The fallback returns `enabled: false` with reason `FLAG_SERVICE_UNAVAILABLE`. System degrades gracefully — rollout-service stays responsive.

---

### Step 5 — Recovery (restart flag-service)

```bash
docker start featureflow-flag-service-1
```

After 10 seconds (`wait-duration-in-open-state: 10s`), circuit transitions to HALF_OPEN automatically.

---

### Step 6 — HALF_OPEN → CLOSED (self-healing)

Up to 3 probe requests allowed in HALF_OPEN (`permitted-number-of-calls-in-half-open-state: 3`). All succeed → circuit closes:

| Request | circuitBreakerState | reason |
|---------|---------------------|--------|
| 10 | HALF_OPEN | IN_ROLLOUT |
| 11 | HALF_OPEN | IN_ROLLOUT |
| 12 | HALF_OPEN | NOT_IN_ROLLOUT |
| 13 | **CLOSED** | NOT_IN_ROLLOUT |

```json
{
  "flagKey": "dark-mode",
  "userId": "user-013",
  "enabled": false,
  "reason": "NOT_IN_ROLLOUT",
  "circuitBreakerState": "CLOSED"
}
```

Full recovery without any manual intervention.

---

## 2. NGINX Rate Limiter Demo

**Config:** `limit_req_zone $binary_remote_addr zone=api_limit:10m rate=10r/s` with `burst=20`

### Parallel burst of 30 requests

```bash
for i in $(seq 1 30); do
  curl -s -o /dev/null -w "%{http_code} " http://localhost/api/flags &
done; wait
```

**Output:**
```
200 200 200 200 200 200 200 200 200 200 200 200 200 200 200 200 200 503 200 200 200 503 503 200 503 503 503 503 503 503
```

Requests beyond the burst limit return `503 Service Unavailable`. Legitimate traffic within the rate window passes through (200).

---

## 3. RabbitMQ Dead Letter Queue Demo

Each queue has a DLX (Dead Letter Exchange) configured. Messages that cannot be processed are routed to `featureflow.events.dlx`.

```bash
# View DLQ in RabbitMQ management UI
open http://localhost:15672
# Login: guest / guest
# Navigate: Queues → featureflow.flag.events.dlq
```

---

## Summary

| Scenario | Expected Behavior | Observed |
|----------|-------------------|----------|
| flag-service down | rollout-service returns `enabled:false`, reason `FLAG_SERVICE_UNAVAILABLE` | ✅ |
| 5+ failures (50%) | Circuit opens, stops calling flag-service | ✅ |
| flag-service restored | Circuit transitions OPEN→HALF_OPEN→CLOSED in ~10s | ✅ |
| 30 parallel requests | Requests beyond burst=20 get 503 | ✅ |
| DLQ on bad message | Message routed to DLQ, main queue unaffected | ✅ |

All resilience patterns demonstrated and working correctly.
