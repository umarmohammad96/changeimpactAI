package com.changeimpact.ai;

import com.changeimpact.api.dto.ImpactReportResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class AiAnalysisClient {

    private final ChatClient chatClient;
    private final PromptTemplates promptTemplate;

    public AiAnalysisClient(ChatClient.Builder chatClientBuilder, PromptTemplates promptTemplate) {
        this.chatClient = chatClientBuilder.build();
        this.promptTemplate = promptTemplate;
    }

    public ImpactReportResponse analyze(String sourceCode, String changeDescription) {
        String renderedPrompt = promptTemplate.render(sourceCode, changeDescription);

        try {
            ImpactReportResponse response = chatClient.prompt()
                    .user(renderedPrompt)
                    .call()
                    .entity(ImpactReportResponse.class);

            if (response == null) {
                throw new IllegalStateException("AI returned an empty impact analysis response.");
            }
            return response;
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Failed to analyze code impact with AI: " + ex.getMessage(), ex);
        }
    }
}
