package com.hrushi.Telemetry.Analyser.collector.latency;

import com.hrushi.Telemetry.Analyser.collector.Collector;
import com.hrushi.Telemetry.Analyser.collector.support.HostResolver;
import com.hrushi.Telemetry.Analyser.collector.support.Stopwatch;
import com.hrushi.Telemetry.Analyser.config.Collectorproperties;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
@ConditionalOnProperty(prefix = "collector.latency", name = "http-enabled", havingValue = "true")
public class HttpLatencyCollector implements Collector {

    private final Collectorproperties props;
    private final HttpClient client;
    private final String host;

    public HttpLatencyCollector(Collectorproperties props) {
        this.props = props;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.host = HostResolver.resolve(props);
    }

    @Override
    public String name() {
        return "latency.http";
    }

    @Override
    public Duration period() {
        return props.getLatency().getHttpPeriod();
    }

    @Override
    public List<TelemetryPoint> collect() {
        List<TelemetryPoint> out = new ArrayList<>();
        for (Collectorproperties.HttpLatencyTarget t : props.getLatency().getHttpTargets()) {
            double valueMs = probe(t);

            Map<String, String> labels = new HashMap<>();
            labels.put("host", host);
            labels.put("target", t.getTarget());
            labels.put("method", "GET");

            out.add(new TelemetryPoint(
                    Instant.now(),
                    "latency.http.ms",
                    valueMs,
                    host,
                    labels
            ));
        }
        return out;
    }

    private double probe(Collectorproperties.HttpLatencyTarget t) {
        int attempts = Math.max(1, t.getRetries() + 1);
        for (int i = 0; i < attempts; i++) {
            try {
                Stopwatch sw = new Stopwatch();
                HttpRequest req = HttpRequest.newBuilder(URI.create(t.getUrl()))
                        .timeout(t.getTimeout())
                        .GET()
                        .build();
                client.send(req, HttpResponse.BodyHandlers.discarding());
                return (double) sw.elapsedMillis();
            } catch (Exception ignored) {
                // retry
            }
        }
        return -1.0; // failure sentinel
    }
}
