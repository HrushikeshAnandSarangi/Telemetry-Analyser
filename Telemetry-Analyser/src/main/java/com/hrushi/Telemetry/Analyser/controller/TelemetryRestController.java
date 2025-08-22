package com.hrushi.Telemetry.Analyser.controller;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.service.TelemetryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryRestController {
    private final TelemetryService telemetryService;
    public TelemetryRestController(TelemetryService telemetryService){
        this.telemetryService=telemetryService;
    }

    @GetMapping("/{metricType}")
    public List<TelemetryData> getRecentTelemetry(@PathVariable String metricType, @RequestParam(defaultValue = "10") int limit){
        return telemetryService.getRecentTelemetry(metricType,limit);
    }

}
