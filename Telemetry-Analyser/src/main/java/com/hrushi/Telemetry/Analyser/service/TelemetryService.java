package com.hrushi.Telemetry.Analyser.service;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TelemetryService {
    static final int MAX_LIMIT = 1000;

    private final TelemetryRepository telemetryRepository;

    public TelemetryService(TelemetryRepository telemetryRepository) {
        this.telemetryRepository = telemetryRepository;
    }

    public TelemetryData saveTelemetry(String metricType, double metricValue, String hostname) {
        return telemetryRepository.save(new TelemetryData(Instant.now(), metricType, metricValue, hostname, null));
    }

    public List<TelemetryData> getRecentTelemetry(String metricType, int limit) {
        int size = Math.min(Math.max(limit, 1), MAX_LIMIT);
        return telemetryRepository.findByMetricTypeOrderByTimestampDesc(metricType, PageRequest.of(0, size));
    }

    @Transactional
    public void saveAll(List<TelemetryPoint> points) {
        if (points == null || points.isEmpty()) {
            return;
        }
        List<TelemetryData> rows = points.stream()
                .map(p -> new TelemetryData(p.ts(), p.metric(), p.value(), p.source(), formatLabels(p.labels())))
                .toList();
        telemetryRepository.saveAll(rows);
    }

    static String formatLabels(Map<String, String> labels) {
        if (labels == null || labels.isEmpty()) {
            return null;
        }
        return labels.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(","));
    }
}
