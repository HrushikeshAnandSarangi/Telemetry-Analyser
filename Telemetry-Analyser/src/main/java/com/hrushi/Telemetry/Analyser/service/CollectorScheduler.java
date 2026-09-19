package com.hrushi.Telemetry.Analyser.service;

import com.hrushi.Telemetry.Analyser.collector.CollectorRegistry;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CollectorScheduler {
    private final TelemetryService telemetryService;
    private final CollectorRegistry registry;

    public CollectorScheduler(TelemetryService telemetryService, CollectorRegistry registry) {
        this.telemetryService = telemetryService;
        this.registry = registry;
    }

    @Scheduled(fixedRateString = "${collector.fixed-rate:5s}")
    public void collectMetrics() {
        List<TelemetryPoint> points = registry.collectAll();
        telemetryService.saveAll(points);
    }
}
