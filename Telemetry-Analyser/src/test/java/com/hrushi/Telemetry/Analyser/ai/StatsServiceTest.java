package com.hrushi.Telemetry.Analyser.ai;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatsServiceTest {
    private final Instant now = Instant.parse("2026-01-01T01:00:00Z");
    private final TelemetryRepository repo = mock(TelemetryRepository.class);
    private final StatsService service = new StatsService(repo, Clock.fixed(now, ZoneOffset.UTC));

    private static List<TelemetryData> rows(double... values) {
        return java.util.Arrays.stream(values)
                .mapToObj(v -> new TelemetryData(Instant.EPOCH, "m", v, "h", null))
                .toList();
    }

    @Test
    void computesMinMaxAvgAndP95IgnoringSentinels() {
        double[] values = IntStream.rangeClosed(1, 100).asDoubleStream().toArray();
        List<TelemetryData> data = new java.util.ArrayList<>(rows(values));
        data.addAll(rows(-1, -1));
        when(repo.findByMetricTypeAndTimestampBetween(eq("m"), any(), any())).thenReturn(data);

        MetricStats stats = service.stats("m", now.minusSeconds(60), now);

        assertThat(stats.count()).isEqualTo(100);
        assertThat(stats.min()).isEqualTo(1);
        assertThat(stats.max()).isEqualTo(100);
        assertThat(stats.avg()).isCloseTo(50.5, within(1e-9));
        assertThat(stats.p95()).isEqualTo(95);
    }

    @Test
    void emptyWindowGivesZeroedStats() {
        when(repo.findByMetricTypeAndTimestampBetween(eq("m"), any(), any())).thenReturn(List.of());

        assertThat(service.recentStats("m", Duration.ofMinutes(5))).isEqualTo(MetricStats.empty("m"));
    }

    @Test
    void compareReportsPercentChangeAgainstThePreviousWindow() {
        Duration window = Duration.ofMinutes(10);
        when(repo.findByMetricTypeAndTimestampBetween("m", now.minus(window), now)).thenReturn(rows(30, 30));
        when(repo.findByMetricTypeAndTimestampBetween("m", now.minus(window.multipliedBy(2)), now.minus(window)))
                .thenReturn(rows(20, 20));

        WindowComparison cmp = service.compare("m", window);

        assertThat(cmp.current().avg()).isEqualTo(30);
        assertThat(cmp.previous().avg()).isEqualTo(20);
        assertThat(cmp.avgChangePercent()).isCloseTo(50.0, within(1e-9));
    }
}
