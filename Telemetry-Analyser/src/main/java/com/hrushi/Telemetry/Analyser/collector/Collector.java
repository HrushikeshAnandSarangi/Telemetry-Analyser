package com.hrushi.Telemetry.Analyser.collector;

import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;

import java.time.Duration;
import java.util.List;

public interface Collector {
    String name();
    Duration period();
    List<TelemetryPoint> collect();

}
