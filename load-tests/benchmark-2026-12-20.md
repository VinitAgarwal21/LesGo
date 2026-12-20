# k6 Activity Feed Benchmark — 2026-12-20

## Environment

- Scenario: `load-tests/activities-smoke.js`
- Target: `http://localhost/api/events`
- Virtual users: 100
- Duration: 120 seconds
- Infrastructure: Docker Compose with Spring Boot, PostgreSQL/PostGIS, Redis, Kafka, Prometheus, and Grafana

## Results

- HTTP requests: 11,900
- Request rate: 98.89 requests/second
- Failed requests: 0.00%
- Checks passed: 23,800 / 23,800
- Average latency: 8.98 ms
- Median latency: 6.02 ms
- p95 latency: 16.94 ms
- Maximum latency: 288.59 ms

## Thresholds

- `http_req_failed rate<0.05`: PASSED
- `http_req_duration p(95)<750`: PASSED

This is a local development benchmark, not a production or distributed AWS capacity test.
