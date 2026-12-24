package com.changeimpact.ai;

import com.changeimpact.api.dto.ImpactReportResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class AiAnalysisClient {

    private final ChatClient chatClient;
    private final PromptTemplates promptTemplates;

    public AiAnalysisClient(ChatClient.Builder chatClientBuilder, PromptTemplates promptTemplates) {
        this.chatClient = chatClientBuilder.build();
        this.promptTemplates = promptTemplates;
    }

    public ImpactReportResponse analyze(String sourceLabel, String context, String content) {
        // TODO: Format the prompt with promptTemplates, call chatClient, and map to ImpactReportResponse.
        throw new UnsupportedOperationException("TODO: implement AiAnalysisClient.analyze");
    }
}
