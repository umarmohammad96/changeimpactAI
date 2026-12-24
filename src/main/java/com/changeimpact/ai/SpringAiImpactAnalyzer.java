package com.changeimpact.ai;

import com.changeimpact.api.dto.ImpactReportResponse;
import com.changeimpact.service.SourceInput;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class SpringAiImpactAnalyzer implements ImpactAnalyzer {

    private final ChatClient chatClient;
    private final Resource promptTemplate;
    private final String geminiApiKey;

    public SpringAiImpactAnalyzer(
            ChatClient.Builder chatClientBuilder,
            @Value("classpath:prompts/stage0-impact-analysis.st") Resource promptTemplate,
            @Value("${spring.ai.google.genai.api-key:}") String geminiApiKey
    ) {
        this.chatClient = chatClientBuilder.build();
        this.promptTemplate = promptTemplate;
        this.geminiApiKey = geminiApiKey;
    }

    @Override
    public ImpactReportResponse analyze(SourceInput input) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new AiAnalysisException("GEMINI_API_KEY is not configured. Set the environment variable before calling /api/v1/analyze.");
        }

        try {
            ImpactReportResponse report = chatClient.prompt()
                    .user(userSpec -> userSpec
                            .text(promptTemplate)
                            .param("sourceLabel", input.label())
                            .param("sourceType", input.sourceType())
                            .param("context", input.context())
                            .param("content", input.content()))
                    .call()
                    .entity(ImpactReportResponse.class);

            if (report == null) {
                throw new AiAnalysisException("AI provider returned an empty impact report");
            }
            return report;
        } catch (AiAnalysisException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new AiAnalysisException("AI analysis failed: " + ex.getMessage(), ex);
        }
    }
}
