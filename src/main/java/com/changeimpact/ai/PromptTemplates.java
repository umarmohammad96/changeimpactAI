package com.changeimpact.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class PromptTemplates {

    private final String templateText;

    public PromptTemplates(
            @Value("classpath:prompts/stage0-impact-analysis.st") Resource templateResource) {
        try {
            this.templateText = templateResource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load prompt template: " + templateResource.getDescription(), ex);
        }
    }

    public String render(String sourceCode, String changeDescription) {
        String safeDescription = (changeDescription == null || changeDescription.isBlank())
                ? "No change description provided."
                : changeDescription.trim();
        String safeCode = (sourceCode == null) ? "" : sourceCode;

        return templateText
                .replace("{changeDescription}", safeDescription)
                .replace("{sourceCode}", safeCode);
    }
}
