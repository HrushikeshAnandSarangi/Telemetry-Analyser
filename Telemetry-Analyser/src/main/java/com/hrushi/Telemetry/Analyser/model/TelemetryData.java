package com.hrushi.Telemetry.Analyser.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "telemetry_data", indexes = {
        @Index(name = "idx_telemetry_metric_ts", columnList = "metricType,timestamp")
})
public class TelemetryData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private String metricType;

    @Column(nullable = false)
    private double metricValue;

    @Column(nullable = false)
    private String hostname;

    @Column(length = 1024)
    private String labels;

    public TelemetryData() {}

    public TelemetryData(Instant timestamp, String metricType, double metricValue, String hostname, String labels) {
        this.timestamp = timestamp;
        this.metricType = metricType;
        this.metricValue = metricValue;
        this.hostname = hostname;
        this.labels = labels;
    }

    public Long getId() {
        return id;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }

    public double getMetricValue() {
        return metricValue;
    }

    public void setMetricValue(double metricValue) {
        this.metricValue = metricValue;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getLabels() {
        return labels;
    }

    public void setLabels(String labels) {
        this.labels = labels;
    }
}
