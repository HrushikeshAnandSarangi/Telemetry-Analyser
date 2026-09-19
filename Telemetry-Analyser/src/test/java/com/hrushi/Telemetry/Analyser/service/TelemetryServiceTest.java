package com.hrushi.Telemetry.Analyser.service;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TelemetryServiceTest {

    @Mock
    TelemetryRepository repository;

    @Captor
    ArgumentCaptor<List<TelemetryData>> rowsCaptor;

    @Captor
    ArgumentCaptor<Pageable> pageCaptor;

    @Test
    void saveAllMapsPointsToRows() {
        TelemetryService service = new TelemetryService(repository);
        Instant ts = Instant.parse("2026-01-01T00:00:00Z");

        service.saveAll(List.of(new TelemetryPoint(ts, "cpu.utilization", 42.5, "host-a", Map.of("b", "2", "a", "1"))));

        verify(repository).saveAll(rowsCaptor.capture());
        TelemetryData row = rowsCaptor.getValue().get(0);
        assertThat(row.getTimestamp()).isEqualTo(ts);
        assertThat(row.getMetricType()).isEqualTo("cpu.utilization");
        assertThat(row.getMetricValue()).isEqualTo(42.5);
        assertThat(row.getHostname()).isEqualTo("host-a");
        assertThat(row.getLabels()).isEqualTo("a=1,b=2");
    }

    @Test
    void saveAllIgnoresEmptyInput() {
        TelemetryService service = new TelemetryService(repository);

        service.saveAll(List.of());
        service.saveAll(null);

        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void recentTelemetryHonoursLimit() {
        TelemetryService service = new TelemetryService(repository);

        service.getRecentTelemetry("cpu.utilization", 25);

        verify(repository).findByMetricTypeOrderByTimestampDesc(eq("cpu.utilization"), pageCaptor.capture());
        assertThat(pageCaptor.getValue().getPageSize()).isEqualTo(25);
    }

    @Test
    void recentTelemetryClampsLimit() {
        TelemetryService service = new TelemetryService(repository);

        service.getRecentTelemetry("m", 0);
        service.getRecentTelemetry("m", 1_000_000);

        verify(repository, org.mockito.Mockito.times(2))
                .findByMetricTypeOrderByTimestampDesc(eq("m"), pageCaptor.capture());
        assertThat(pageCaptor.getAllValues().get(0).getPageSize()).isEqualTo(1);
        assertThat(pageCaptor.getAllValues().get(1).getPageSize()).isEqualTo(TelemetryService.MAX_LIMIT);
    }
}
