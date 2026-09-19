package com.hrushi.Telemetry.Analyser.ai;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.service.TelemetryService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/**
 * The only data access the model gets. Every method is read-only and bounded, so the model
 * cannot run arbitrary queries.
 */
@Component
public class MetricTools {
    static final int MAX_RECENT = 50;
    static final int MAX_WINDOW_MINUTES = 24 * 60;

    private final TelemetryService telemetryService;
    private final StatsService statsService;

    public MetricTools(TelemetryService telemetryService, StatsService statsService) {
        this.telemetryService = telemetryService;
        this.statsService = statsService;
    }

    @Tool(description = "List the metric names that have data, for example cpu.utilization")
    public List<String> listMetrics() {
        return statsService.metricTypes();
    }

    @Tool(description = "Get the most recent raw readings of one metric, newest first")
    public List<TelemetryData> getRecentMetrics(
            @ToolParam(description = "Metric name, for example cpu.utilization") String metric,
            @ToolParam(description = "How many readings, at most 50") int limit) {
        return telemetryService.getRecentTelemetry(metric, Math.min(limit, MAX_RECENT));
    }

    @Tool(description = "Get min, max, average and p95 of one metric over the last N minutes")
    public MetricStats getStats(
            @ToolParam(description = "Metric name") String metric,
            @ToolParam(description = "Window length in minutes, at most 1440") int windowMinutes) {
        return statsService.recentStats(metric, window(windowMinutes));
    }

    @Tool(description = "Compare the last N minutes of a metric with the N minutes before that")
    public WindowComparison compareWindows(
            @ToolParam(description = "Metric name") String metric,
            @ToolParam(description = "Window length in minutes, at most 1440") int windowMinutes) {
        return statsService.compare(metric, window(windowMinutes));
    }

    private static Duration window(int minutes) {
        return Duration.ofMinutes(Math.min(Math.max(minutes, 1), MAX_WINDOW_MINUTES));
    }
}
