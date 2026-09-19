package com.hrushi.Telemetry.Analyser.controller;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.service.TelemetryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TelemetryRestController.class)
class TelemetryRestControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    TelemetryService service;

    @Test
    void returnsRecentTelemetryAndPassesLimit() throws Exception {
        when(service.getRecentTelemetry("cpu.utilization", 5)).thenReturn(
                List.of(new TelemetryData(Instant.parse("2026-01-01T00:00:00Z"), "cpu.utilization", 12.0, "h", null)));

        mvc.perform(get("/api/telemetry/cpu.utilization").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].metricType").value("cpu.utilization"))
                .andExpect(jsonPath("$[0].metricValue").value(12.0));

        verify(service).getRecentTelemetry("cpu.utilization", 5);
    }
}
