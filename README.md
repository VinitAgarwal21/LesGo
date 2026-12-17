# LesGo prototype

LesGo is a city activity discovery prototype. The runnable slice includes JWT registration/login, public activity discovery, authenticated activity hosting, join requests with creator approval and capacity checks, PostGIS-backed PostgreSQL migrations, and transactional outbox publication to Kafka. Notification matching and delivery are intentionally not implemented.

## Run with Docker

Prerequisites: Docker Desktop with Compose enabled.

```powershell
docker compose up --build
```

Open http://localhost. The API is available at http://localhost:8080 and the health endpoint at http://localhost:8080/actuator/health. Compose uses local development credentials; override `POSTGRES_PASSWORD` and `JWT_SECRET` before exposing the stack outside your machine.

Stop the stack with `docker compose down`. Add `-v` only when you intend to delete the local database, Kafka, and uploads data.

## Local frontend development

Run the backend and its PostGIS/Kafka dependencies with Compose, then run `npm install` and `npm run dev` from `frontend/`. Vite proxies `/api` requests to `localhost:8080`.

## Milestone 5 starting point

`load-tests/activities-smoke.js` provides a small k6 feed check (`k6 run load-tests/activities-smoke.js`). It is a smoke test, not a benchmark report. The Compose file defines the local service topology and persistent volumes. Production-grade Terraform for ECS/MSK/RDS/ElastiCache, secrets management, CI, measured k6 reports, and full failure/concurrency testing remain Milestone 5 work.