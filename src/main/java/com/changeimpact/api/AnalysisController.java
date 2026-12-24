package com.changeimpact.api;

import com.changeimpact.api.dto.AnalyzeRequest;
import com.changeimpact.api.dto.ImpactReportResponse;
import com.changeimpact.service.ImpactAnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AnalysisController {

    private final ImpactAnalysisService impactAnalysisService;

    public AnalysisController(ImpactAnalysisService impactAnalysisService) {
        this.impactAnalysisService = impactAnalysisService;
    }

    @PostMapping("/analyze")
    public ImpactReportResponse analyze(@Valid @RequestBody AnalyzeRequest request) {
        // TODO: Add any HTTP-level handling you want (e.g., ResponseEntity, headers).
        return impactAnalysisService.analyze(request);
    }
}
