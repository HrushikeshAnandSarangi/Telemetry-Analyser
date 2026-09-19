package com.hrushi.Telemetry.Analyser.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Periodically asks the model for a health report built from aggregates, never raw rows. Registered by AiConfig. */
public class HealthReportJob {
    public record Report(Instant generatedAt, String text) {
    }

    private static final Logger log = LoggerFactory.getLogger(HealthReportJob.class);

    private final AiAssistant assistant;
    private final StatsService statsService;
    private final AiProperties props;
    private final AtomicReference<Report> latest = new AtomicReference<>();

    public HealthReportJob(AiAssistant assistant, StatsService statsService, AiProperties props) {
        this.assistant = assistant;
        this.statsService = statsService;
        this.props = props;
    }

    @Scheduled(fixedRateString = "${telemetry.ai.report-interval:15m}", initialDelayString = "${telemetry.ai.report-interval:15m}")
    public void generate() {
        String text = statsText();
        if (text.isEmpty()) {
            return;
        }
        try {
            latest.set(new Report(Instant.now(), assistant.summarize(text)));
        } catch (RuntimeException e) {
            log.warn("Health report failed: {}", e.getMessage());
        }
    }

    public Report latest() {
        return latest.get();
    }

    String statsText() {
        List<String> lines = statsService.metricTypes().stream()
                .map(m -> statsService.recentStats(m, props.getReportWindow()))
                .filter(s -> s.count() > 0)
                .map(s -> "%s: count=%d min=%.2f max=%.2f avg=%.2f p95=%.2f"
                        .formatted(s.metric(), s.count(), s.min(), s.max(), s.avg(), s.p95()))
                .toList();
        return String.join("\n", lines);
    }
}
