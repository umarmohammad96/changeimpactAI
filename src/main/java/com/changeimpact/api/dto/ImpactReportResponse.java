package com.changeimpact.api.dto;

import java.util.List;

/**
 * Honest Stage 0 structured output.
 * Because no repository graph exists yet, analysisMode is SINGLE_FILE_HEURISTIC
 * and cross-file callers that cannot be verified must appear in unknowns.
 */
public record ImpactReportResponse(
        String analysisMode,
        String sourceLabel,
        RiskLevel riskLevel,
        String summary,
        List<AffectedComponent> affectedComponents,
        List<PotentialRegression> potentialRegressions,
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
            String symbol,
            String impactType,
            String confidence,
            String reason,
            List<String> evidence
    ) {
    }

    public record PotentialRegression(
            String description,
            RiskLevel severity
    ) {
    }
}
