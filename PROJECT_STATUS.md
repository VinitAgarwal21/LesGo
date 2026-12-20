# City Companion (LesGo) — Project Status

> Last Updated: 2026-12-20
> Status: Runnable Milestones 1–5 prototype complete; production AWS deployment and distributed benchmarking remain

## Implemented

- [x] Java 21 / Spring Boot backend with JWT authentication and refresh-token rotation
- [x] User profile, location, interests, notification preferences, and public/private user APIs
- [x] Activity discovery, nearby PostGIS search, hosting, join requests, creator review, and capacity-safe approval
- [x] PostgreSQL 16/PostGIS migrations through Flyway
- [x] Kafka transactional outbox, event envelopes, processed-event idempotency, failed-event persistence, DLQ, and replay APIs
- [x] Notification persistence, location matching, WebSocket/STOMP infrastructure, and notification frontend polling
- [x] Redis JSON activity-feed cache with cache invalidation
- [x] React/Vite frontend integrated with auth, discovery, hosting, join requests, and notifications
- [x] Docker Compose for frontend, backend, PostGIS, Kafka, Redis, Prometheus, and Grafana
- [x] Prometheus metrics endpoint and provisioned Grafana dashboard
- [x] Unit tests and local k6 benchmark execution
- [x] AWS Terraform foundation for ECR, ECS, RDS, ElastiCache, and MSK

## Verified

- Maven `verify` and Docker backend build pass.
- Frontend npm production build passes.
- Docker Compose configuration passes.
- The full local stack runs with seven services.
- Flyway migrations 1–3 are applied, including the notification table.
- Live health, activity feed, Redis cache, Prometheus, Grafana, Kafka, PostgreSQL, and notification APIs were checked.
- k6 100-VU benchmark passed: 11,900 requests, 0.00% failures, 23,800/23,800 checks, and 16.94 ms p95. Report: `load-tests/benchmark-2026-12-20.md`.

## Remaining Production Work

- [ ] Complete JWT-authenticated STOMP session handling and Redis Pub/Sub cross-instance delivery.
- [ ] Extend Kafka retry topics/DLQ handling across every domain consumer.
- [ ] Add Testcontainers integration and distributed concurrency/fault-tolerance suites.
- [ ] Execute benchmarks across multiple backend replicas and AWS-equivalent environments.
- [ ] Complete ECS task definitions/services, ALB, IAM, Secrets Manager, TLS, CI/CD, and alarms.

## Local Ports

- Frontend: 80
- Backend: 8080
- PostgreSQL: 5432
- Redis: 6379
- Kafka: 9093
- Prometheus: 9090
- Grafana: 3000
