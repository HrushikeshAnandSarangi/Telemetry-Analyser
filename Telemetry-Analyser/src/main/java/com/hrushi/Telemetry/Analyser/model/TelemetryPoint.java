package com.hrushi.Telemetry.Analyser.model;

import org.springframework.context.annotation.Primary;

import java.time.Instant;
import java.util.Map;

public record TelemetryPoint(
        Instant ts,
        String metric,
        double value,
        String source,
        Map<String,String> labels
) {

}
