# City Companion (LesGo) — Project Status

> Last Updated: 2026-12-18
> Status: Runnable prototype; core Milestone 1 flows implemented, remaining hardening tracked below

## Completed Features
- [x] Spring Boot auth (register/login/refresh/logout) and user persistence
- [x] Activity discovery and authenticated activity creation over PostGIS-backed PostgreSQL
- [x] Join request submission, creator review, pessimistic locking, and capacity-safe approval
- [x] Transactional outbox publisher to Kafka, verified with activity and join topics
- [x] React/Vite frontend integrated with auth, discovery, hosting, join requests, and review
- [x] Docker Compose for frontend, backend, PostGIS, Kafka, and Redis
- [x] k6 activity-feed smoke script scaffold

## Remaining Features
- [ ] Milestone 1 hardening: user profile/interests/location management, nearby/category filters, and automated unit/integration tests
- [ ] Milestone 2 completion: idempotent consumers, retry/DLQ handling, failed-event inspection and replay
- [ ] Milestone 3 notifications intentionally deferred as requested
- [ ] Milestone 4: Redis caching, consumer scaling, fault-tolerance tests, and Prometheus/Grafana dashboards
- [ ] Milestone 5: executed k6 benchmarks/reports and AWS ECS/MSK/RDS/ElastiCache Terraform and deployment docs

## Architecture Decisions
1. **Modular Monolith**: Packages under `com.citycompanion` (`auth`, `user`, `activity`, `joinrequest`, `location`, `notification`, `kafka`, `outbox`, `analytics`, `config`, `common`) with strict service/repository boundaries so Kafka consumers or modules can later be extracted into microservices.
2. **Database & Spatial**: PostgreSQL 16 + PostGIS 3.4 with Flyway migrations; `GEOGRAPHY(Point, 4326)` with GiST index for accurate meter/km radius queries (`ST_DWithin`, `ST_Distance`).
3. **Kafka & Reliability**: Apache Kafka in KRaft mode locally (`apache/kafka:3.8.0`), PostgreSQL-backed Transactional Outbox (`outbox_events` with `FOR UPDATE SKIP LOCKED` polling publisher), `processed_events` table for consumer idempotency, Spring Kafka `@RetryableTopic` / custom exponential-backoff retry topics + DLQ (`*.dlq`) with failed-message inspection & controlled replay API.
4. **Concurrency Control**: Pessimistic row lock (`SELECT ... FOR UPDATE`) + atomic conditional slot decrement on `activities` when approving join requests so capacity cannot be exceeded under concurrent approvals.
5. **Cross-instance WebSockets**: STOMP over WebSocket authenticated via JWT in `CONNECT` header, backed by Redis Pub/Sub (`notifications:ws`) so multiple backend replicas deliver real-time updates to any connected user.

## Verification
- Backend packaged successfully with Maven inside the Java 21 Docker build.
- Frontend production build passed with npm.
- `docker compose config -q` passed; all five services reached running/healthy state.
- Live checks passed for registration, activity creation/feed, join request, creator approval, and slot decrement.
- Kafka console consumer received `ACTIVITY_CREATED`, `JOIN_REQUESTED`, and `JOIN_APPROVED`; corresponding outbox rows were `PUBLISHED`.
- Maven `verify` passes with unit tests covering successful slot consumption and rejection of over-capacity approval.
- Broader Testcontainers integration/concurrency suites are still outstanding; k6 file is a smoke-test scaffold, not an executed benchmark.

## Known Limitations
- Join requests use pessimistic locking for approval capacity, but broader concurrency/load testing remains outstanding.
- Docker Compose uses development credentials and is for local prototyping only.
- Host Kafka port is 9093 to avoid conflict with an unrelated local container already using 9092.

## Next Tasks
1. Add automated Testcontainers coverage for auth, activity lifecycle, join approval capacity, and outbox publication.
2. Implement remaining user profile/location APIs and nearby/category discovery queries.
3. Add idempotent Kafka consumers, retry/DLQ workflows, and consumer replay/inspection.
4. Execute and record k6 benchmarks; add production AWS infrastructure and deployment guidance.
