package com.hrushi.Telemetry.Analyser.ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SpringAiAssistantTest {

    private static SpringAiAssistant assistant(StubChatModel model) {
        return new SpringAiAssistant(ChatClient.builder(model).defaultSystem(SpringAiAssistant.SYSTEM_PROMPT).build());
    }

    @Test
    void askSendsQuestionAndReturnsReply() {
        StubChatModel model = new StubChatModel("CPU looks fine.");

        String answer = assistant(model).ask("How is the CPU?");

        assertThat(answer).isEqualTo("CPU looks fine.");
        assertThat(model.prompts).hasSize(1);
        assertThat(model.prompts.get(0).getContents()).contains("How is the CPU?");
    }

    @Test
    void explainParsesStructuredReply() {
        StubChatModel model = new StubChatModel("{\"summary\":\"Spike at noon\",\"likelyCauses\":[\"batch job\",\"GC\"]}");
        Anomaly anomaly = new Anomaly(Instant.parse("2026-01-01T12:00:00Z"), "cpu.utilization", "h", 95, 20, 6.5);

        AnomalyExplanation result = assistant(model).explain(List.of(anomaly));

        assertThat(result.summary()).isEqualTo("Spike at noon");
        assertThat(result.likelyCauses()).containsExactly("batch job", "GC");
        assertThat(model.prompts.get(0).getContents()).contains("cpu.utilization").contains("z-score 6.50");
    }

    @Test
    void summarizeSendsOnlyTheAggregateText() {
        StubChatModel model = new StubChatModel("All healthy.");

        String report = assistant(model).summarize("cpu.utilization: count=10 avg=12.00");

        assertThat(report).isEqualTo("All healthy.");
        assertThat(model.prompts.get(0).getContents()).contains("cpu.utilization: count=10 avg=12.00");
    }
}
