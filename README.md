# Telemetry Analyser

A telemetry monitoring tool that collects system and network metrics, stores them in PostgreSQL, streams them live, and (in progress) uses Spring AI to answer questions about your metrics and explain anomalies.

> **Status:** early development. The collectors and scheduling exist; persistence, the AI features and the dashboard are still being built. Benchmark methodology and results are tracked in [BENCHMARKS.md](BENCHMARKS.md).

## Components

| Path | Description |
| --- | --- |
| `Telemetry-Analyser/` | Spring Boot 3.5 backend (Java 21, Maven) |
| `Telemetry-Analyser Desktop/` | Electron + React + TypeScript (Vite) desktop client |
| `BENCHMARKS.md` | Benchmark methodology and results |

## Backend features

- **Collectors:** CPU, memory, and HTTP latency probes with per-target timeout and retries.
- **Scheduler:** collection intervals are configurable in `application.yml`.
- **API:** REST endpoint `GET /api/telemetry/{metricType}?limit=N` and a WebSocket handler for live data.
- **Cleanup:** scheduled task for removing old telemetry.
- **Spring AI (planned):** natural-language questions over your metrics, periodic health summaries, and explanations for detected anomalies.
## Requirements

- JDK 21
- PostgreSQL 14+
- Node.js 20+ (desktop client)
- An OpenAI API key (only for the AI features)

## Getting started

### 1. Database

Create a database and user matching `application.properties` (or change the values):

```sql
CREATE DATABASE telemetrydb;
CREATE USER telemetry_user WITH PASSWORD 'telemetry_pass';
GRANT ALL PRIVILEGES ON DATABASE telemetrydb TO telemetry_user;
```

The default credentials are for local development only. Do not reuse them anywhere else.

### 2. Backend

```bash
cd Telemetry-Analyser
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd spring-boot:run`. The server starts on port 8080. The AI features are optional. To enable them later, set your OpenAI key through an environment variable rather than committing it.

### 3. Desktop client

```bash
cd "Telemetry-Analyser Desktop"
npm install
npm run dev
```

## Configuration

Collector settings live in `Telemetry-Analyser/src/main/resources/application.yml`:

```yaml
collector:
  fixedRate: 5s
  system:
    cpuEnabled: true
    memoryEnabled: true
  latency:
    httpEnabled: true
    httpPeriod: 10s
    httpTargets:
      - target: my-api
        url: https://api.example.com/health
        timeout: 3s
        retries: 0
```

## Roadmap

1. Finish persistence and clean up configuration and secrets
2. Spring AI: ask-your-metrics, health summaries, anomaly explanations
3. Live streaming and richer API
4. Real dashboard in the desktop app
5. Benchmarking of the collectors, storage and API
6. CI and Docker packaging
