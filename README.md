# LesGo | City Companion

LesGo is a location-aware activity discovery platform. It helps people find and host local activities, request to join a group, and coordinate participation. The current prototype focuses on the core activity workflow and the backend event pipeline; notification matching and delivery are intentionally deferred.

## Features

- Register and authenticate with JWT access and refresh tokens.
- Browse active activities and filter the feed in the frontend by category or search text.
- Create activities with a location, schedule, category, and participant limit.
- Submit join requests; activity creators can review, approve, or decline them.
- Protect participant capacity during approval with a pessimistic database row lock.
- Persist domain events in the same PostgreSQL transaction as the activity or join-request change, then publish them asynchronously to Kafka.
- Run the web app, API, PostGIS database, Kafka, and Redis together using Docker Compose.

## Architecture

LesGo is currently a modular Spring Boot monolith. Backend packages separate authentication, users, activities, join requests, the outbox, Kafka event types, and shared API concerns.

```mermaid
flowchart LR
	Browser[React frontend] -->|HTTP /api| Proxy[Nginx reverse proxy]
	Proxy --> API[Spring Boot API]
	API -->|JPA and Flyway| DB[(PostgreSQL 16 + PostGIS)]
	API -->|transactional event record| Outbox[(outbox_events)]
	Publisher[Scheduled outbox publisher] -->|activity and join events| Kafka[(Kafka KRaft)]
	Outbox --> Publisher
	API -. health integration .-> Redis[(Redis)]
```

### Main components

- **Frontend:** React, Vite, and Lucide icons; Nginx serves the production bundle and proxies `/api` to the backend.
- **Backend:** Java 21 and Spring Boot REST APIs, Spring Security/JWT, Spring Data JPA, and Bean Validation.
- **Database:** PostgreSQL 16 with PostGIS 3.4; Flyway applies schema migrations. Activity and user locations are stored with PostGIS geography columns and spatial indexes.
- **Event pipeline:** The PostgreSQL outbox records events transactionally. A scheduled publisher claims pending records using `FOR UPDATE SKIP LOCKED` and publishes them to Kafka with retry/backoff state.
- **Local infrastructure:** Docker Compose starts the app, PostgreSQL/PostGIS, Kafka in KRaft mode, and Redis. Redis is included in the local topology, but caching and notification Pub/Sub features are not implemented yet.

### Current event topics

Activity creation is published to `activity.created`. Join-request creation and decisions are published to `join.requested`, `join.approved`, and `join.rejected`. The outbox path is implemented and has been verified locally. Idempotent Kafka consumers, consumer retry/DLQ handling, and failed-event replay are still future work.

## Run Locally With Docker

### Prerequisites

- Docker Desktop with Docker Compose enabled.
- Ports `80`, `5432`, `6379`, and `8080` available. Kafka is published on host port `9093` because `9092` may already be used by another local Kafka service.
- Node.js/npm for local frontend development, and k6 if you want to run the load-test script.

### Start the complete stack

From the repository root:

```powershell
docker compose up --build -d
```

Compose builds the frontend and backend images, runs Maven verification during the backend image build, then starts the services. On first run, image downloads and Java dependency resolution may take a few minutes.

Open the app at [http://localhost](http://localhost). The API is available at [http://localhost:8080](http://localhost:8080), and its health endpoint is [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health).

Useful commands:

```powershell
docker compose ps
docker compose logs -f backend
docker compose logs -f kafka
docker compose down
```

`docker compose down` keeps the named database, Kafka, Redis, and uploads volumes. Use `docker compose down -v` only when you intentionally want to delete that local data.

### Local frontend development

Keep the Compose backend and dependencies running. In a separate terminal:

```powershell
cd frontend
npm install
npm run dev
```

Vite serves the development frontend at [http://localhost:5173](http://localhost:5173) and proxies `/api` requests to `http://localhost:8080`.

## Tests and Load Checks

Build the backend image to run its Maven `verify` phase and unit tests:

```powershell
docker compose build backend
```

The current unit tests cover successful join approval consuming one slot and rejecting approval when the activity is already full. Broader API, database integration, and concurrency test coverage is still needed.

The k6 script requests the public activity feed. Its current profile is **100 virtual users for 120 seconds**, with thresholds of less than 5% failed HTTP requests and p95 latency below 750 ms. Run it from the repository root against the local stack:

```powershell
k6 run load-tests/activities-smoke.js
```

To target another deployment:

```powershell
$env:BASE_URL = "https://your-host"
k6 run load-tests/activities-smoke.js
```

The script is a load-test starting point. Record and review actual run output before presenting results as a benchmark; no benchmark report is committed yet.

## Milestone Status

### Completed in the current prototype

- **Milestone 1 core slice:** JWT auth, active activity feed, authenticated activity creation, join-request submission and review, capacity-safe approvals, PostGIS-backed persistence, and an integrated React frontend.
- **Milestone 2 foundation:** Kafka KRaft local service, domain event envelopes, PostgreSQL transactional outbox, scheduled publishing, and retry state for publisher failures.
- **Milestone 5 foundation:** Docker Compose topology, health checks, persistent local volumes, and a k6 load-test script.

### Still to complete

- **Milestone 1 hardening:** User profile/interests/location APIs, nearby and category API queries, and broader automated API/database integration tests.
- **Milestone 2 reliability:** Idempotent consumers, consumer retries and DLQs, failed-event inspection, and controlled replay.
- **Milestone 3 notifications:** Location-based matching, notification persistence/fan-out, WebSockets, and notification UI are not implemented by design at this stage.
- **Milestone 4:** Redis caching, consumer scaling, fault-tolerance/concurrency testing, and Prometheus/Grafana dashboards.
- **Milestone 5:** Execute and document k6 benchmarks, verify full-stack behavior under load/failure, and add AWS ECS/MSK/RDS/ElastiCache Terraform and deployment documentation.

See [PROJECT_STATUS.md](PROJECT_STATUS.md) for the tracked implementation checklist and verification notes.

## Configuration and Security Notes

Compose provides local development defaults for database credentials and the JWT signing secret so the prototype can start without extra setup. These defaults are not suitable for shared or production deployments. Set strong values for `POSTGRES_PASSWORD` and `JWT_SECRET` through your local Compose environment before exposing any service beyond your machine. Do not commit real credentials. Production deployment also requires proper secret management, network restrictions, and authenticated Kafka/database access.