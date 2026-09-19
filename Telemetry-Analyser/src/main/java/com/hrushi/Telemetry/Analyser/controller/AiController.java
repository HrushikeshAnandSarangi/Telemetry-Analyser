package com.hrushi.Telemetry.Analyser.controller;

import com.hrushi.Telemetry.Analyser.ai.AiAssistant;
import com.hrushi.Telemetry.Analyser.ai.AiRateLimiter;
import com.hrushi.Telemetry.Analyser.ai.Anomaly;
import com.hrushi.Telemetry.Analyser.ai.AnomalyExplanation;
import com.hrushi.Telemetry.Analyser.ai.AnomalyService;
import com.hrushi.Telemetry.Analyser.ai.HealthReportJob;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    public record AskRequest(String question) {
    }

    public record AskResponse(String answer) {
    }

    private final ObjectProvider<AiAssistant> assistant;
    private final ObjectProvider<HealthReportJob> reportJob;
    private final AnomalyService anomalyService;
    private final AiRateLimiter limiter;

    public AiController(ObjectProvider<AiAssistant> assistant, ObjectProvider<HealthReportJob> reportJob,
                        AnomalyService anomalyService, AiRateLimiter limiter) {
        this.assistant = assistant;
        this.reportJob = reportJob;
        this.anomalyService = anomalyService;
        this.limiter = limiter;
    }

    @PostMapping("/ask")
    public AskResponse ask(@RequestBody AskRequest request) {
        if (request == null || request.question() == null || request.question().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
        }
        return new AskResponse(requireAssistant().ask(request.question()));
    }

    /** Deterministic detection, works without any AI configured. */
    @GetMapping("/anomalies")
    public List<Anomaly> anomalies(@RequestParam String metric, @RequestParam(defaultValue = "60") int minutes) {
        return anomalyService.scan(metric, window(minutes));
    }

    @PostMapping("/anomalies/explain")
    public AnomalyExplanation explain(@RequestParam String metric, @RequestParam(defaultValue = "60") int minutes) {
        AiAssistant ai = requireAssistant();
        List<Anomaly> found = anomalyService.scan(metric, window(minutes));
        if (found.isEmpty()) {
            return new AnomalyExplanation("No anomalies detected in this window.", List.of());
        }
        return ai.explain(found);
    }

    @GetMapping("/report")
    public ResponseEntity<HealthReportJob.Report> report() {
        HealthReportJob job = reportJob.getIfAvailable();
        if (job == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "AI features are disabled");
        }
        HealthReportJob.Report latest = job.latest();
        return latest == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(latest);
    }

    private AiAssistant requireAssistant() {
        AiAssistant ai = assistant.getIfAvailable();
        if (ai == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "AI features are disabled");
        }
        if (!limiter.tryAcquire()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "AI rate limit reached, try again shortly");
        }
        return ai;
    }

    private static Duration window(int minutes) {
        return Duration.ofMinutes(Math.min(Math.max(minutes, 1), 24 * 60));
    }
}
