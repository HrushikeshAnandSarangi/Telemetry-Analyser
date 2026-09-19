package com.hrushi.Telemetry.Analyser.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Default configuration: no key, AI off. The app must start and degrade cleanly. */
@SpringBootTest
@AutoConfigureMockMvc
class AiDisabledTest {

    @Autowired
    MockMvc mvc;

    @Test
    void askReturns503WhenAiIsDisabled() throws Exception {
        mvc.perform(post("/api/ai/ask").contentType(MediaType.APPLICATION_JSON).content("{\"question\":\"hi\"}"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void reportReturns503WhenAiIsDisabled() throws Exception {
        mvc.perform(get("/api/ai/report")).andExpect(status().isServiceUnavailable());
    }

    @Test
    void deterministicAnomalyScanStillWorks() throws Exception {
        mvc.perform(get("/api/ai/anomalies").param("metric", "cpu.utilization")).andExpect(status().isOk());
    }
}
