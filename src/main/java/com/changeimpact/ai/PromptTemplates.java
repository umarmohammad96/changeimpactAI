package com.changeimpact.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class PromptTemplates {

    private final Resource stage0Template;

    public PromptTemplates(
            @Value("classpath:prompts/stage0-impact-analysis.st") Resource stage0Template
    ) {
        this.stage0Template = stage0Template;
    }

    public String formatStage0Prompt(String sourceLabel, String context, String content) {
        // TODO: Load stage0Template and substitute {sourceLabel}, {context}, and {content}.
        throw new UnsupportedOperationException("TODO: implement PromptTemplates.formatStage0Prompt");
    }
}
