package com.hrushi.Telemetry.Analyser.ai;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AnomalyDetectorTest {
    private final AnomalyDetector detector = new AnomalyDetector();
    private final Instant start = Instant.parse("2026-01-01T00:00:00Z");

    private List<TelemetryData> series(double... values) {
        List<TelemetryData> rows = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            rows.add(new TelemetryData(start.plusSeconds(i * 5L), "cpu.utilization", values[i], "h", null));
        }
        return rows;
    }

    private static double[] noisyBaseline(int n) {
        double[] v = new double[n];
        for (int i = 0; i < n; i++) {
            v[i] = 20 + (i % 2 == 0 ? 1 : -1);
        }
        return v;
    }

    @Test
    void flagsASpikeAfterASteadyBaseline() {
        double[] base = noisyBaseline(20);
        double[] values = java.util.Arrays.copyOf(base, 21);
        values[20] = 90;

        List<Anomaly> found = detector.detect(series(values), 3.0);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).value()).isEqualTo(90);
        assertThat(found.get(0).zScore()).isGreaterThan(3.0);
    }

    @Test
    void steadySeriesHasNoAnomalies() {
        assertThat(detector.detect(series(noisyBaseline(40)), 3.0)).isEmpty();
    }

    @Test
    void constantSeriesIsNotDividedByZero() {
        double[] flat = new double[30];
        java.util.Arrays.fill(flat, 5);
        assertThat(detector.detect(series(flat), 3.0)).isEmpty();
    }

    @Test
    void tooLittleHistoryProducesNothing() {
        assertThat(detector.detect(series(1, 1, 1, 100), 3.0)).isEmpty();
    }

    @Test
    void failureSentinelsAreIgnored() {
        double[] base = noisyBaseline(20);
        double[] values = java.util.Arrays.copyOf(base, 21);
        values[20] = -1;

        assertThat(detector.detect(series(values), 3.0)).isEmpty();
    }
}
