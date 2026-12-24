package com.changeimpact.service;

public record SourceInput(
        String label,
        String sourceType,
        String content,
        String context
) {
}
