package com.hrushi.Telemetry.Analyser.ai;

import java.time.Instant;

public record Anomaly(Instant ts, String metric, String hostname, double value, double baselineMean, double zScore) {
}
