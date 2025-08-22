package com.hrushi.Telemetry.Analyser.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "telemetry_data")
public class TelemetryData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private  String metricType;

    @Column(nullable = false)
    private double metricValue;

    @Column(nullable = false)
    private String hostname;

    public  TelemetryData(){}

    public TelemetryData(LocalDateTime timestamp,String metricType, Double metricValue,String hostname){
        this.timestamp=timestamp;
        this.metricType=metricType;
        this.metricValue=metricValue;
        this.hostname=hostname;
    }

    public Long getId() {
        return Id;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public double getMetricValue() {
        return metricValue;
    }

    public String getHostname() {
        return hostname;
    }

    public void setMetricValue(double metricValue) {
        this.metricValue = metricValue;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
