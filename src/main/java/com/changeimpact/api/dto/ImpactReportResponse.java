package com.changeimpact.api.dto;

import java.util.List;

/**
 * Immutable structured output DTO populated by Spring AI and returned by
 * POST /api/v1/analyze (Stage 0).
 */
public record ImpactReportResponse(
        String summary,
        RiskLevel riskLevel,
        List<AffectedComponent> affectedComponents,
        List<String> potentialRegressions,
        List<String> recommendedTests,
        List<String> unknowns
) {
    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH,
        UNKNOWN
    }

    public record AffectedComponent(
            String component,
            String reason
    ) {
    }
}
