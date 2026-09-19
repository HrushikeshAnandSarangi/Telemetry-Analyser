# Benchmarks

Results have not been measured yet. This file describes what will be measured and how. Every result table below is empty on purpose and will be filled in once the runs are done.

## Scope

| Area | What is measured |
| --- | --- |
| Collectors | Time taken by one CPU, memory and HTTP latency collection cycle |
| Ingestion | Points per second written to PostgreSQL through `TelemetryService.saveAll` |
| Query API | Latency of `GET /api/telemetry/{metricType}` at different limits and table sizes |
| WebSocket | Delay between a point being saved and a client receiving it |
| Anomaly detection | Time to score a window of points at different window sizes |
| AI layer | Latency and token use per request, measured with a stubbed model (dry run) |

## Method

- **Dry runs only for now.** No API keys are configured. The AI layer is benchmarked against a stub `ChatModel` that returns a fixed reply, so only our own code (tool calls, prompt building, aggregation) is timed. No real model calls are made.
- Backend micro-benchmarks use JMH. Ingestion and API benchmarks use Testcontainers PostgreSQL with a seeded table.
- Each benchmark runs warmup iterations before measured iterations. Results report median, p95 and p99, not just the mean.
- The machine, JDK version, PostgreSQL version and row counts are recorded next to every result.

## Environment

Not recorded yet.

## Results

### Collectors

| Collector | Median | p95 | p99 |
| --- | --- | --- | --- |
| CPU | | | |
| Memory | | | |
| HTTP latency | | | |

### Ingestion

| Batch size | Points per second |
| --- | --- |
| | |

### Query API

| Table rows | Limit | Median | p95 |
| --- | --- | --- | --- |
| | | | |

### WebSocket

| Connected clients | Median delay | p95 delay |
| --- | --- | --- |
| | | |

### Anomaly detection

| Window size | Median | p95 |
| --- | --- | --- |
| | | |

### AI layer (stubbed model)

| Operation | Median | p95 |
| --- | --- | --- |
| Tool call round trip | | |
| Prompt build and aggregation | | |

## Reproducing

Commands will be added once the benchmark modules exist.
