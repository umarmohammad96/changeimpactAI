package com.changeimpact.service;

import com.changeimpact.ai.ImpactAnalyzer;
import com.changeimpact.api.dto.AnalyzeRequest;
import com.changeimpact.api.dto.ImpactReportResponse;
import org.springframework.stereotype.Service;

/**
 * Stage 0 orchestration layer.
 * Stage 1 will plug deterministic AST parsing and reverse-BFS graph traversal in here
 * without changing the REST controller contract.
 */
@Service
public class ImpactAnalysisService {

    private final SourceInputResolver sourceInputResolver;
    private final ImpactAnalyzer impactAnalyzer;

    public ImpactAnalysisService(SourceInputResolver sourceInputResolver, ImpactAnalyzer impactAnalyzer) {
        this.sourceInputResolver = sourceInputResolver;
        this.impactAnalyzer = impactAnalyzer;
    }

    public ImpactReportResponse analyze(AnalyzeRequest request) {
        SourceInput input = sourceInputResolver.resolve(request);
        return impactAnalyzer.analyze(input);
    }
}
