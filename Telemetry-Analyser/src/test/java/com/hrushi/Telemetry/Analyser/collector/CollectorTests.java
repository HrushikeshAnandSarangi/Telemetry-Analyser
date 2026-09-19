package com.hrushi.Telemetry.Analyser.collector;

import com.hrushi.Telemetry.Analyser.collector.system.CpuCollector;
import com.hrushi.Telemetry.Analyser.config.Collectorproperties;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import com.sun.management.OperatingSystemMXBean;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CollectorTests {

    @Test
    void cpuCollectorReportsPercentage() {
        OperatingSystemMXBean os = mock(OperatingSystemMXBean.class);
        when(os.getSystemCpuLoad()).thenReturn(0.25);

        List<TelemetryPoint> points = new CpuCollector(new Collectorproperties(), os, "h").collect();

        assertThat(points).hasSize(1);
        assertThat(points.get(0).metric()).isEqualTo("cpu.utilization");
        assertThat(points.get(0).value()).isEqualTo(25.0);
        assertThat(points.get(0).source()).isEqualTo("h");
    }

    @Test
    void cpuCollectorReportsSentinelWhenLoadUnavailable() {
        OperatingSystemMXBean os = mock(OperatingSystemMXBean.class);
        when(os.getSystemCpuLoad()).thenReturn(-1.0);

        assertThat(new CpuCollector(new Collectorproperties(), os, "h").collect().get(0).value()).isEqualTo(-1.0);
    }

    @Test
    void registryTurnsCollectorFailureIntoStatusPoint() {
        Collector broken = new Collector() {
            public String name() { return "broken"; }
            public Duration period() { return Duration.ofSeconds(1); }
            public List<TelemetryPoint> collect() { throw new IllegalStateException("boom"); }
        };

        List<TelemetryPoint> out = new CollectorRegistry(List.of(broken)).collectAll();

        assertThat(out).hasSize(1);
        assertThat(out.get(0).metric()).isEqualTo("provider.status");
        assertThat(out.get(0).value()).isEqualTo(-1.0);
        assertThat(out.get(0).labels()).containsEntry("provider", "broken");
    }
}
