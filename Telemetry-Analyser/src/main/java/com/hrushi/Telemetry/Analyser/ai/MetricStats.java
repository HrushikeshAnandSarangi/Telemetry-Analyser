package com.hrushi.Telemetry.Analyser.ai;

/** Aggregate of one metric over a time window. All values are 0 when {@code count} is 0. */
public record MetricStats(String metric, long count, double min, double max, double avg, double p95) {

    public static MetricStats empty(String metric) {
        return new MetricStats(metric, 0, 0, 0, 0, 0);
    }
}
