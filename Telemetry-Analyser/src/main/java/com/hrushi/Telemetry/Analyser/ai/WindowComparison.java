package com.hrushi.Telemetry.Analyser.ai;

/** Stats for the latest window next to the window just before it. */
public record WindowComparison(MetricStats current, MetricStats previous, double avgChangePercent) {
}
