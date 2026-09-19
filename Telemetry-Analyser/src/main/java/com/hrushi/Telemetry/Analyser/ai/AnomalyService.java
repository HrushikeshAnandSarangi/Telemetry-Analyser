package com.hrushi.Telemetry.Analyser.ai;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class AnomalyService {
    private final TelemetryRepository repository;
    private final AnomalyDetector detector;
    private final AiProperties props;

    public AnomalyService(TelemetryRepository repository, AnomalyDetector detector, AiProperties props) {
        this.repository = repository;
        this.detector = detector;
        this.props = props;
    }

    public List<Anomaly> scan(String metric, Duration window) {
        Instant now = Instant.now();
        List<TelemetryData> rows = repository.findByMetricTypeAndTimestampBetween(metric, now.minus(window), now).stream()
                .sorted(Comparator.comparing(TelemetryData::getTimestamp))
                .toList();
        return detector.detect(rows, props.getAnomalyZThreshold());
    }
}
