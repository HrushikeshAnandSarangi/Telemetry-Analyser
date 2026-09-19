package com.hrushi.Telemetry.Analyser.ai;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;

/** Computes aggregates in plain Java so the model only ever sees summaries, not raw rows. */
@Service
public class StatsService {
    private final TelemetryRepository repository;
    private final Clock clock;

    @Autowired
    public StatsService(TelemetryRepository repository) {
        this(repository, Clock.systemUTC());
    }

    StatsService(TelemetryRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public MetricStats stats(String metric, Instant from, Instant to) {
        // Negative values are failure sentinels written by the collectors, not measurements.
        List<Double> values = repository.findByMetricTypeAndTimestampBetween(metric, from, to).stream()
                .map(TelemetryData::getMetricValue)
                .filter(v -> v >= 0)
                .sorted()
                .toList();
        if (values.isEmpty()) {
            return MetricStats.empty(metric);
        }
        DoubleSummaryStatistics s = values.stream().mapToDouble(Double::doubleValue).summaryStatistics();
        return new MetricStats(metric, s.getCount(), s.getMin(), s.getMax(), s.getAverage(), percentile(values, 95));
    }

    public MetricStats recentStats(String metric, Duration window) {
        Instant now = clock.instant();
        return stats(metric, now.minus(window), now);
    }

    public WindowComparison compare(String metric, Duration window) {
        Instant now = clock.instant();
        MetricStats current = stats(metric, now.minus(window), now);
        MetricStats previous = stats(metric, now.minus(window.multipliedBy(2)), now.minus(window));
        double change = previous.count() == 0 || previous.avg() == 0
                ? 0
                : (current.avg() - previous.avg()) / previous.avg() * 100.0;
        return new WindowComparison(current, previous, change);
    }

    public List<String> metricTypes() {
        return repository.findDistinctMetricTypes().stream().sorted(Comparator.naturalOrder()).toList();
    }

    /** Nearest-rank percentile over an ascending list. */
    static double percentile(List<Double> sorted, int pct) {
        int rank = (int) Math.ceil(pct / 100.0 * sorted.size());
        return sorted.get(Math.max(rank, 1) - 1);
    }
}
