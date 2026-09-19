package com.hrushi.Telemetry.Analyser.task;

import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Component
public class TelemetryCleanupTask {
    private static final Logger log = LoggerFactory.getLogger(TelemetryCleanupTask.class);

    private final TelemetryRepository repository;
    private final Duration retention;

    public TelemetryCleanupTask(TelemetryRepository repository,
                                @Value("${collector.retention:30m}") Duration retention) {
        this.repository = repository;
        this.retention = retention;
    }

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void cleanupOldTelemetry() {
        int deleted = repository.deleteOlderThan(Instant.now().minus(retention));
        if (deleted > 0) {
            log.info("Cleanup: deleted {} old records", deleted);
        }
    }
}
