package com.hrushi.Telemetry.Analyser.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "telemetry.ai")
public class AiProperties {
    private boolean enabled = false;
    private int maxRequestsPerMinute = 20;
    private Duration reportInterval = Duration.ofMinutes(15);
    private Duration reportWindow = Duration.ofMinutes(15);
    private double anomalyZThreshold = 3.0;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getMaxRequestsPerMinute() {
        return maxRequestsPerMinute;
    }

    public void setMaxRequestsPerMinute(int maxRequestsPerMinute) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    public Duration getReportInterval() {
        return reportInterval;
    }

    public void setReportInterval(Duration reportInterval) {
        this.reportInterval = reportInterval;
    }

    public Duration getReportWindow() {
        return reportWindow;
    }

    public void setReportWindow(Duration reportWindow) {
        this.reportWindow = reportWindow;
    }

    public double getAnomalyZThreshold() {
        return anomalyZThreshold;
    }

    public void setAnomalyZThreshold(double anomalyZThreshold) {
        this.anomalyZThreshold = anomalyZThreshold;
    }
}
