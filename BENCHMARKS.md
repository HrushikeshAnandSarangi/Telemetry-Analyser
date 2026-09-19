# Benchmarks

These are dry-run numbers from a single machine. They are useful for spotting regressions and for comparing cases against each other. They are not production capacity figures.

## What was and was not measured

- **Database is in-memory H2**, not PostgreSQL. Docker and a PostgreSQL server were not available, so ingestion and query numbers will be different on a real PostgreSQL instance (network hop, disk, connection pool). Re-run on PostgreSQL before quoting them anywhere.
- **The AI layer uses a stub chat model** that returns a fixed reply. No API key was configured and no request left the machine. These numbers cover only our own code: prompt building, structured output parsing, and the tool methods. Real model latency and token use are not measured.
- **The query API is measured through MockMvc**, so it includes controller, service, JPA and JSON serialisation but not the HTTP server or network.
- **HTTP latency collector** was measured against a local loopback server, so it shows collector overhead, not real internet latency.
- **WebSocket delay is not measured.** Live broadcast of new points is not implemented yet (the handler only echoes), so there is nothing meaningful to time.
- Each case is a single JVM run with warmup, no forking. The machine was a desktop in normal use, so expect noise. The first query case (1,000 rows) also ran while the JVM was still warming up, which is why it looks slower than the larger tables.

## Environment

| Item | Value |
| --- | --- |
| JDK | 23.0.1 |
| OS | Windows 11 |
| CPUs | 12 |
| Max heap | 1880 MB |
| Database | H2 in-memory (PostgreSQL compatibility mode) |
| Spring Boot | 3.5.4 |
| Spring AI | 1.0.1 |
| Run date | 2026-09-20 |

## Method

- A small harness in `BenchmarkSuiteTest` runs untimed warmup iterations, then times each call with `System.nanoTime()`.
- It reports median, p95 and p99 per call. Ops/sec is derived from the median and the number of items handled per call.
- The suite is tagged `benchmark` and excluded from normal test runs and CI.

## Results

### Collectors

| Collector | Median (ms) | p95 (ms) | p99 (ms) |
| --- | --- | --- | --- |
| CPU | 0.0009 | 0.0011 | 0.0025 |
| Memory | 0.0050 | 0.0067 | 0.0099 |
| HTTP latency (loopback, 1 target) | 1.6992 | 2.3383 | 2.9164 |

### Ingestion (`TelemetryService.saveAll`, H2)

| Batch size | Median (ms) | p95 (ms) | p99 (ms) | Points per second |
| --- | --- | --- | --- | --- |
| 1 | 1.3895 | 2.2916 | 2.8439 | about 720 |
| 10 | 2.0924 | 4.6496 | 8.2244 | about 4,780 |
| 100 | 9.1316 | 13.4567 | 16.9493 | about 10,950 |
| 1000 | 46.7984 | 60.8636 | 64.8976 | about 21,370 |

### Query API (`GET /api/telemetry/{metric}?limit=N`, via MockMvc)

| Table rows | Limit | Median (ms) | p95 (ms) | p99 (ms) |
| --- | --- | --- | --- | --- |
| 1,000 | 10 | 5.0714 | 7.0751 | 10.5691 |
| 1,000 | 100 | 4.9532 | 6.2808 | 6.9137 |
| 1,000 | 1000 | 9.6741 | 15.3670 | 19.8682 |
| 10,000 | 10 | 2.6566 | 3.3726 | 3.8929 |
| 10,000 | 100 | 3.0043 | 3.8179 | 4.2913 |
| 10,000 | 1000 | 9.4671 | 13.7053 | 24.1785 |
| 50,000 | 10 | 1.9412 | 2.6391 | 2.8777 |
| 50,000 | 100 | 2.6992 | 3.7238 | 4.1741 |
| 50,000 | 1000 | 8.4450 | 13.1857 | 19.8251 |

In these runs latency grows with the limit but not with table size. The entity declares a `(metricType, timestamp)` index, which is the likely reason, but that was not verified with a query plan.

### Anomaly detection (rolling z-score, plain Java)

| Window size (points) | Median (ms) | p95 (ms) | p99 (ms) |
| --- | --- | --- | --- |
| 100 | 0.1189 | 0.1994 | 0.2643 |
| 1,000 | 0.4353 | 0.8158 | 0.9627 |
| 10,000 | 2.4382 | 2.9233 | 3.0537 |

### AI layer (stub model, no network)

| Operation | Median (ms) | p95 (ms) | p99 (ms) |
| --- | --- | --- | --- |
| `ask` round trip (no tool call fired) | 0.0304 | 0.0916 | 0.1833 |
| `explain` with structured output parsing (3 anomalies) | 2.1946 | 3.6641 | 4.5048 |
| Tool `getStats` (10,000 rows in window) | 23.2405 | 30.7107 | 35.4715 |
| Tool `compareWindows` (10,000 rows in window) | 24.3072 | 30.8699 | 32.2030 |
| Aggregation plus prompt build (10,000 rows) | 22.9567 | 26.0760 | 32.9013 |

The tool and aggregation cost is dominated by loading the window's rows from the database and computing stats in Java. If that becomes a bottleneck, the next step is computing min, max, average and percentile in SQL instead.

## Reproducing

```bash
cd Telemetry-Analyser
./mvnw test -Pbenchmark
```

Results are printed with a `BENCH` prefix and written to `Telemetry-Analyser/target/benchmark-results.md`. To benchmark against PostgreSQL, point the test datasource at a local database and rerun.
