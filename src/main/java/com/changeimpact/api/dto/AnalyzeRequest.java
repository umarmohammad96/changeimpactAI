package com.changeimpact.api.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

/**
 * Stage 0 request payload.
 * Provide exactly one primary input: raw diff, raw sourceCode, or a sandboxed local filePath.
 */
public record AnalyzeRequest(
        @Size(max = 200, message = "sourceLabel must be at most 200 characters")
        String sourceLabel,

        String diff,

        String sourceCode,

        @Size(max = 500, message = "filePath must be at most 500 characters")
        String filePath,

        @Size(max = 1000, message = "context must be at most 1000 characters")
        String context
) {
    @AssertTrue(message = "Provide exactly one of 'diff', 'sourceCode', or 'filePath'")
    public boolean hasExactlyOneInput() {
        int count = 0;
        if (hasText(diff)) {
            count++;
        }
        if (hasText(sourceCode)) {
            count++;
        }
        if (hasText(filePath)) {
            count++;
        }
        return count == 1;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
