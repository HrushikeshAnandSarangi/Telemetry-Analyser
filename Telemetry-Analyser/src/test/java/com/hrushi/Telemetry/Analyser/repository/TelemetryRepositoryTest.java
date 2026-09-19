package com.hrushi.Telemetry.Analyser.repository;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TelemetryRepositoryTest {

    @Autowired
    TelemetryRepository repository;

    @Test
    void returnsNewestFirstAndRespectsPageSize() {
        Instant now = Instant.now();
        for (int i = 0; i < 5; i++) {
            repository.save(new TelemetryData(now.minusSeconds(i), "cpu.utilization", i, "h", null));
        }
        repository.save(new TelemetryData(now, "memory.utilization", 1, "h", null));

        List<TelemetryData> rows = repository.findByMetricTypeOrderByTimestampDesc("cpu.utilization", PageRequest.of(0, 3));

        assertThat(rows).hasSize(3);
        assertThat(rows).extracting(TelemetryData::getMetricValue).containsExactly(0.0, 1.0, 2.0);
    }

    @Test
    void deletesOnlyRowsOlderThanCutoff() {
        Instant now = Instant.now();
        repository.save(new TelemetryData(now.minus(Duration.ofHours(2)), "m", 1, "h", null));
        repository.save(new TelemetryData(now, "m", 2, "h", null));

        int deleted = repository.deleteOlderThan(now.minus(Duration.ofHours(1)));

        assertThat(deleted).isEqualTo(1);
        assertThat(repository.findAll()).extracting(TelemetryData::getMetricValue).containsExactly(2.0);
    }
}
