package com.hrushi.Telemetry.Analyser.ai;

import org.springframework.ai.chat.client.ChatClient;

import java.util.List;
import java.util.stream.Collectors;

public class SpringAiAssistant implements AiAssistant {
    public static final String SYSTEM_PROMPT = """
            You are an assistant for a telemetry monitoring tool. Use the provided tools to read metrics.
            Never invent numbers. If the tools return no data, say so. Negative metric values are failure
            markers, not measurements. Keep answers short and concrete.""";

    private final ChatClient chatClient;

    public SpringAiAssistant(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String ask(String question) {
        return chatClient.prompt().user(question).call().content();
    }

    @Override
    public AnomalyExplanation explain(List<Anomaly> anomalies) {
        String described = anomalies.stream()
                .map(a -> "%s on %s at %s: value %.2f, baseline mean %.2f, z-score %.2f"
                        .formatted(a.metric(), a.hostname(), a.ts(), a.value(), a.baselineMean(), a.zScore()))
                .collect(Collectors.joining("\n"));
        return chatClient.prompt()
                .user("These anomalies were flagged by a statistical detector. Explain what they may mean "
                        + "and list likely causes. Do not claim certainty.\n" + described)
                .call()
                .entity(AnomalyExplanation.class);
    }

    @Override
    public String summarize(String statsText) {
        return chatClient.prompt()
                .user("Write a short health report (at most 5 lines) from these aggregated stats:\n" + statsText)
                .call()
                .content();
    }
}
