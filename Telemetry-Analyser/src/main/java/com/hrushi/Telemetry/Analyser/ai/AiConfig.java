package com.hrushi.Telemetry.Analyser.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Only active when {@code telemetry.ai.enabled=true}. It also needs a chat model, which means
 * {@code spring.ai.model.chat=openai} and an API key. With the defaults none of this loads and
 * the collector runs on its own.
 */
@Configuration
@ConditionalOnProperty(prefix = "telemetry.ai", name = "enabled", havingValue = "true")
public class AiConfig {

    @Bean
    public ChatClient telemetryChatClient(ChatClient.Builder builder, MetricTools tools) {
        return builder
                .defaultSystem(SpringAiAssistant.SYSTEM_PROMPT)
                .defaultTools(tools)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    public HealthReportJob healthReportJob(AiAssistant aiAssistant, StatsService statsService, AiProperties props) {
        return new HealthReportJob(aiAssistant, statsService, props);
    }

    @Bean
    public AiAssistant aiAssistant(ChatClient telemetryChatClient) {
        return new SpringAiAssistant(telemetryChatClient);
    }
}
