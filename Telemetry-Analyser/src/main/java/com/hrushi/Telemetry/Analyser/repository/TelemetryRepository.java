package com.hrushi.Telemetry.Analyser.repository;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TelemetryRepository extends JpaRepository<TelemetryData, Long> {

    List<TelemetryData> findByMetricTypeAndTimestampBetween(
            String metricType,
            LocalDateTime start,
            LocalDateTime end
    );

    // keep your old fixed-top-10 method (if other callers still use it)
    List<TelemetryData> findTop10ByMetricTypeOrderByTimestampDesc(String metricType);

    // NEW: lets you fetch the most recent N by passing PageRequest.of(0, N)
    List<TelemetryData> findByMetricTypeOrderByTimestampDesc(String metricType, Pageable pageable);

    // Optional handy helper (latest single record)
    TelemetryData findTopByMetricTypeOrderByTimestampDesc(String metricType);
}
