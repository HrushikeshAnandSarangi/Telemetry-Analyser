package com.hrushi.Telemetry.Analyser.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Full application context with AI switched on but a stub model, so no key and no network. */
@SpringBootTest(properties = "telemetry.ai.enabled=true")
@AutoConfigureMockMvc
class AiEndToEndDryRunTest {

    @TestConfiguration
    static class StubModelConfig {
        @Bean
        StubChatModel stubChatModel() {
            return new StubChatModel("Everything looks healthy.");
        }
    }

    @Autowired
    MockMvc mvc;

    @Test
    void askGoesThroughTheRealWiringToTheStubModel() throws Exception {
        mvc.perform(post("/api/ai/ask").contentType(MediaType.APPLICATION_JSON).content("{\"question\":\"How is CPU?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Everything looks healthy."));
    }

    @Test
    void reportIsEmptyUntilTheJobHasRun() throws Exception {
        mvc.perform(get("/api/ai/report")).andExpect(status().isNoContent());
    }

    @Test
    void blankQuestionIsRejected() throws Exception {
        mvc.perform(post("/api/ai/ask").contentType(MediaType.APPLICATION_JSON).content("{\"question\":\" \"}"))
                .andExpect(status().isBadRequest());
    }
}
