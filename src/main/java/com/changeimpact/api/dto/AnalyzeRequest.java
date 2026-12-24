package com.changeimpact.api.dto;

import jakarta.validation.constraints.Size;

/**
 * Immutable request payload for POST /api/v1/analyze (Stage 0).
 * Callers may supply either a local filePath or raw inline content.
 * Cross-field validation (ensuring at least one input is provided) is handled
 * in the resolver/service layer.
 */
public record AnalyzeRequest(
        String filePath,

        @Size(max = 50_000, message = "content must not exceed 50,000 characters")
        String content,

        String changeDescription
) {
}
