package com.hrushi.Telemetry.Analyser.ai;

import com.hrushi.Telemetry.Analyser.collector.latency.HttpLatencyCollector;
import com.hrushi.Telemetry.Analyser.collector.system.CpuCollector;
import com.hrushi.Telemetry.Analyser.collector.system.MemoryCollector;
import com.hrushi.Telemetry.Analyser.config.Collectorproperties;
import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import com.hrushi.Telemetry.Analyser.service.TelemetryService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Dry-run benchmarks: in-memory H2, stub chat model, local HTTP server, no network and no API keys.
 * Excluded from normal builds. Run with: ./mvnw test -Pbenchmark
 * Results are written to target/benchmark-results.md.
 */
@Tag("benchmark")
@TestMethodOrder(MethodOrderer.MethodName.class)
@SpringBootTest(properties = {
        "collector.retention=3650d",
        "collector.fixed-rate=1h",
        "telemetry.ai.enabled=false"
})
@AutoConfigureMockMvc
class BenchmarkSuiteTest {

    record Result(String group, String name, String detail, double medianMs, double p95Ms, double p99Ms, double opsPerSec) {
    }

    private static final List<Result> RESULTS = new ArrayList<>();

    @Autowired TelemetryService service;
    @Autowired TelemetryRepository repository;
    @Autowired MockMvc mvc;

    /** Runs {@code op} untimed for warmup, then times each of {@code iterations} calls. */
    private static Result measure(String group, String name, String detail, int warmup, int iterations,
                                  long opsPerCall, Runnable op) {
        for (int i = 0; i < warmup; i++) {
            op.run();
        }
        long[] ns = new long[iterations];
        for (int i = 0; i < iterations; i++) {
            long t0 = System.nanoTime();
            op.run();
            ns[i] = System.nanoTime() - t0;
        }
        Arrays.sort(ns);
        double median = ns[iterations / 2] / 1e6;
        double p95 = ns[(int) Math.min(iterations - 1, Math.ceil(iterations * 0.95) - 1)] / 1e6;
        double p99 = ns[(int) Math.min(iterations - 1, Math.ceil(iterations * 0.99) - 1)] / 1e6;
        double ops = median == 0 ? 0 : opsPerCall / (median / 1000.0);
        Result r = new Result(group, name, detail, median, p95, p99, ops);
        RESULTS.add(r);
        System.out.printf("BENCH %-12s %-28s %-22s median=%.4fms p95=%.4fms p99=%.4fms%n", group, name, detail, median, p95, p99);
        return r;
    }

    private void seed(String metric, int rows, long spacingMs) {
        Instant now = Instant.now();
        List<TelemetryData> batch = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            batch.add(new TelemetryData(now.minusMillis(i * spacingMs), metric, 20 + (i % 7), "bench-host", null));
            if (batch.size() == 1000) {
                repository.saveAll(batch);
                batch.clear();
            }
        }
        repository.saveAll(batch);
    }

    @Test
    void b1_collectors() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ex -> {
            ex.sendResponseHeaders(200, -1);
            ex.close();
        });
        server.start();
        try {
            Collectorproperties props = new Collectorproperties();
            props.setSourceHost("bench");
            Collectorproperties.HttpLatencyTarget target = new Collectorproperties.HttpLatencyTarget();
            target.setTarget("local");
            target.setUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/");
            target.setTimeout(Duration.ofSeconds(2));
            props.getLatency().setHttpTargets(List.of(target));

            CpuCollector cpu = new CpuCollector(props);
            MemoryCollector mem = new MemoryCollector(props);
            HttpLatencyCollector http = new HttpLatencyCollector(props);

            measure("collectors", "cpu", "1 point", 200, 2000, 1, cpu::collect);
            measure("collectors", "memory", "1 point", 200, 2000, 1, mem::collect);
            measure("collectors", "http latency (loopback)", "1 target", 50, 500, 1, http::collect);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void b2_ingestion() {
        int[] sizes = {1, 10, 100, 1000};
        int[] iters = {500, 300, 100, 30};
        for (int s = 0; s < sizes.length; s++) {
            final int size = sizes[s];
            List<TelemetryPoint> points = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                points.add(new TelemetryPoint(Instant.now(), "bench.ingest", i, "bench-host", Map.of("k", "v")));
            }
            measure("ingestion", "saveAll", "batch=" + size, Math.max(5, iters[s] / 5), iters[s], size,
                    () -> service.saveAll(points));
            repository.deleteAllInBatch();
        }
    }

    @Test
    void b3_queryApi() {
        int[] tableSizes = {1_000, 10_000, 50_000};
        int[] limits = {10, 100, 1000};
        for (int rows : tableSizes) {
            repository.deleteAllInBatch();
            seed("bench.query", rows, 1000);
            for (int limit : limits) {
                measure("query api", "GET /api/telemetry/{metric}", "rows=" + rows + " limit=" + limit, 30, 200, 1, () -> {
                    try {
                        mvc.perform(get("/api/telemetry/bench.query").param("limit", String.valueOf(limit))).andReturn();
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                });
            }
        }
        repository.deleteAllInBatch();
    }

    @Test
    void b4_anomalyDetection() {
        AnomalyDetector detector = new AnomalyDetector();
        for (int size : new int[]{100, 1_000, 10_000}) {
            List<TelemetryData> rows = new ArrayList<>();
            Instant start = Instant.now().minusSeconds(size);
            for (int i = 0; i < size; i++) {
                double v = 20 + (i % 5) + (i % 997 == 0 ? 60 : 0);
                rows.add(new TelemetryData(start.plusSeconds(i), "bench.anomaly", v, "h", null));
            }
            measure("anomaly", "detect (z-score)", "window=" + size, 50, size >= 10_000 ? 100 : 300, size,
                    () -> detector.detect(rows, 3.0));
        }
    }

    @Test
    void b5_aiLayerStubbedModel() {
        repository.deleteAllInBatch();
        seed("bench.stats", 10_000, 10);
        StatsService stats = new StatsService(repository);
        MetricTools tools = new MetricTools(service, stats);

        StubChatModel askModel = new StubChatModel("ok");
        SpringAiAssistant ask = new SpringAiAssistant(ChatClient.builder(askModel).defaultSystem(SpringAiAssistant.SYSTEM_PROMPT).build());
        measure("ai (stub)", "ask round trip", "stub model, no tools fired", 200, 2000, 1, () -> ask.ask("How is CPU?"));
        askModel.prompts.clear();

        StubChatModel explainModel = new StubChatModel("{\"summary\":\"s\",\"likelyCauses\":[\"a\",\"b\"]}");
        SpringAiAssistant explain = new SpringAiAssistant(ChatClient.builder(explainModel).build());
        List<Anomaly> anomalies = List.of(
                new Anomaly(Instant.now(), "cpu.utilization", "h", 95, 20, 6.5),
                new Anomaly(Instant.now(), "cpu.utilization", "h", 91, 20, 6.0),
                new Anomaly(Instant.now(), "cpu.utilization", "h", 88, 20, 5.7));
        measure("ai (stub)", "explain (parse structured)", "3 anomalies", 200, 2000, 1, () -> explain.explain(anomalies));
        explainModel.prompts.clear();

        measure("ai (stub)", "tool getStats", "10k rows in window", 10, 100, 1, () -> tools.getStats("bench.stats", 15));
        measure("ai (stub)", "tool compareWindows", "10k rows in window", 10, 100, 1, () -> tools.compareWindows("bench.stats", 15));
        measure("ai (stub)", "aggregation + prompt build", "1 metric, 10k rows", 10, 100, 1, () -> {
            MetricStats s = stats.recentStats("bench.stats", Duration.ofMinutes(15));
            explainModel.prompts.clear();
            new SpringAiAssistant(ChatClient.builder(new StubChatModel("ok")).build())
                    .summarize("%s: count=%d avg=%.2f p95=%.2f".formatted(s.metric(), s.count(), s.avg(), s.p95()));
        });
        repository.deleteAllInBatch();
    }

    @AfterAll
    static void writeResults() throws IOException {
        StringBuilder md = new StringBuilder();
        md.append("| Group | Benchmark | Case | Median (ms) | p95 (ms) | p99 (ms) | Ops/sec |\n");
        md.append("| --- | --- | --- | --- | --- | --- | --- |\n");
        for (Result r : RESULTS) {
            md.append("| %s | %s | %s | %.4f | %.4f | %.4f | %.0f |\n"
                    .formatted(r.group(), r.name(), r.detail(), r.medianMs(), r.p95Ms(), r.p99Ms(), r.opsPerSec()));
        }
        String env = "java=%s os=%s %s cpus=%d maxHeapMb=%d%n".formatted(
                System.getProperty("java.version"), System.getProperty("os.name"), System.getProperty("os.version"),
                Runtime.getRuntime().availableProcessors(), Runtime.getRuntime().maxMemory() / (1024 * 1024));
        Files.writeString(Path.of("target", "benchmark-results.md"), "<!-- " + env.strip() + " -->\n" + md);
        System.out.println("BENCH environment: " + env);
    }
}
