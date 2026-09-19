package com.hrushi.Telemetry.Analyser.repository;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface TelemetryRepository extends JpaRepository<TelemetryData, Long> {

    List<TelemetryData> findByMetricTypeAndTimestampBetween(String metricType, Instant start, Instant end);

    List<TelemetryData> findByMetricTypeOrderByTimestampDesc(String metricType, Pageable pageable);

    TelemetryData findTopByMetricTypeOrderByTimestampDesc(String metricType);

    @Query("SELECT DISTINCT t.metricType FROM TelemetryData t")
    List<String> findDistinctMetricTypes();

    @Modifying
    @Query("DELETE FROM TelemetryData t WHERE t.timestamp < :cutoff")
    int deleteOlderThan(@Param("cutoff") Instant cutoff);
}
