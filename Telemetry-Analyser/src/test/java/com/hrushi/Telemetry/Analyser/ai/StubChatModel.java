package com.hrushi.Telemetry.Analyser.ai;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.ArrayList;
import java.util.List;

/** Fixed-reply model for dry runs. Records prompts so tests can assert on what was sent. */
public class StubChatModel implements ChatModel {
    private final String reply;
    public final List<Prompt> prompts = new ArrayList<>();

    public StubChatModel(String reply) {
        this.reply = reply;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        return new ChatResponse(List.of(new Generation(new AssistantMessage(reply))));
    }
}
