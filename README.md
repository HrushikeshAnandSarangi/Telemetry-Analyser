# Telemetry Analyser

A telemetry monitoring service. It collects system and network metrics, stores them in PostgreSQL, lets remote agents push metrics over gRPC, and uses Spring AI to answer questions about your metrics and explain anomalies.

The AI features are optional and off by default. Without them the service is a plain collector, store and REST API.

## Status

| Area | State |
| --- | --- |
| Collectors, storage, REST API, cleanup | Working |
| gRPC ingest for remote agents | Working |
| Anomaly detection | Working |
| Spring AI assistant (ask, explain, health report) | Working, tested with a stub model only |
| Live WebSocket streaming | Not done, the handler only echoes messages |
| Desktop client | Not done, still the Vite starter template |

## Components

| Path | Description |
| --- | --- |
| `Telemetry-Analyser/` | Spring Boot 3.5 backend (Java 21, Maven) |
| `Telemetry-Analyser Desktop/` | Electron, React and TypeScript (Vite) client, work in progress |
| `BENCHMARKS.md` | Benchmark method and results |
| `.github/workflows/ci.yml` | Runs the backend tests on every push and pull request |

## How it works

1. Collectors (CPU, memory, HTTP latency) produce telemetry points on a schedule.
2. `TelemetryService` stores them in PostgreSQL. A cleanup task deletes rows older than the retention period.
3. Remote agents can send points to the `TelemetryIngest` gRPC service instead of running a collector locally.
4. A rolling z-score detector flags anomalies in plain Java.
5. When AI is enabled, a Spring AI `ChatClient` answers questions using read-only tools and explains the anomalies the detector found. The model never queries the database directly and never decides what counts as an anomaly.

## Requirements

- JDK 21 or newer
- PostgreSQL 14 or newer to run the service
- Node.js 20 or newer for the desktop client
- An OpenAI API key, only if you enable the AI features

Running the tests needs none of these except the JDK. Tests use in-memory H2 and a stub chat model.

## Getting started

### 1. Database

```sql
CREATE DATABASE telemetrydb;
CREATE USER telemetry_user WITH PASSWORD '<choose-a-password>';
GRANT ALL PRIVILEGES ON DATABASE telemetrydb TO telemetry_user;
```

### 2. Run the backend

```bash
cd Telemetry-Analyser
export DB_PASSWORD='<the-password-you-chose>'
./mvnw spring-boot:run
```

On Windows PowerShell use `$env:DB_PASSWORD='...'` and `.\mvnw.cmd spring-boot:run`. The server listens on port 8080.

### 3. Desktop client (optional)

```bash
cd "Telemetry-Analyser Desktop"
npm install
npm run dev
```

## Configuration

Settings live in `Telemetry-Analyser/src/main/resources/application.yml`. Secrets come from environment variables and are never committed.

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/telemetrydb` | JDBC URL |
| `DB_USER` | `telemetry_user` | Database user |
| `DB_PASSWORD` | empty | Database password |
| `OPENAI_API_KEY` | unset | Only needed for the AI features |

Collector settings:

```yaml
collector:
  fixed-rate: 5s
  retention: 30m
  system:
    cpu-enabled: true
    memory-enabled: true
  latency:
    http-enabled: true
    http-period: 10s
    http-targets:
      - target: my-api
        url: https://api.example.com/health
        timeout: 3s
        retries: 0
```

## Enabling the AI features

Nothing is sent to any model until you turn this on. Set:

```yaml
spring:
  ai:
    model:
      chat: openai
    openai:
      api-key: ${OPENAI_API_KEY}
telemetry:
  ai:
    enabled: true
    max-requests-per-minute: 20
    anomaly-z-threshold: 3.0
```

The model can only call these read-only tools: list metrics, get recent readings (capped at 50), get stats for a window, and compare two windows. Windows are capped at 24 hours. Health reports are built from aggregated stats, not raw rows.

## API

| Method and path | Description | Needs AI |
| --- | --- | --- |
| `GET /api/telemetry/{metricType}?limit=N` | Latest readings, newest first (limit 1 to 1000) | No |
| `GET /api/ai/anomalies?metric=M&minutes=60` | Anomalies found by the z-score detector | No |
| `POST /api/ai/ask` with `{"question": "..."}` | Answer a question about your metrics | Yes |
| `POST /api/ai/anomalies/explain?metric=M&minutes=60` | Explain detected anomalies | Yes |
| `GET /api/ai/report` | Latest scheduled health report | Yes |
| `/actuator/health` | Service health | No |

AI endpoints return `503` when AI is disabled and `429` when the per-minute limit is reached.

### gRPC ingest

The contract is in `Telemetry-Analyser/src/main/proto/telemetry.proto`. A remote agent calls `TelemetryIngest.Push` with a list of points and gets back how many were accepted.

## Testing

```bash
cd Telemetry-Analyser
./mvnw test
```

This runs unit, repository, web and full-context tests against in-memory H2. The AI tests use a stub chat model, so no key or network access is needed. GitHub Actions runs the same command on every push and pull request.

## Benchmarks

Benchmarks are opt in and are not part of `./mvnw test`:

```bash
./mvnw test -Pbenchmark
```

Method, caveats and results are in [BENCHMARKS.md](BENCHMARKS.md).

## Roadmap

- Live streaming of new points over WebSocket
- Real dashboard in the desktop client, including an ask panel
- Time-range and aggregate endpoints, DTOs instead of entities
- Benchmarks against PostgreSQL and real model latency once keys are configured
- Dockerfile and container packaging
