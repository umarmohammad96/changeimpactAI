package com.changeimpact.ai;

import com.changeimpact.api.dto.ImpactReportResponse;
import com.changeimpact.service.SourceInput;

/**
 * Provider-agnostic AI reasoning contract so tests and future providers
 * can swap implementations cleanly.
 */
public interface ImpactAnalyzer {
    ImpactReportResponse analyze(SourceInput input);
}
