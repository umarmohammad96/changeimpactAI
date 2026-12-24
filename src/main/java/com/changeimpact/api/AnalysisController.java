package com.changeimpact.api;

import com.changeimpact.api.dto.AnalyzeRequest;
import com.changeimpact.api.dto.ImpactReportResponse;
import com.changeimpact.service.ImpactAnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AnalysisController {

    private final ImpactAnalysisService impactAnalysisService;

    public AnalysisController(ImpactAnalysisService impactAnalysisService) {
        this.impactAnalysisService = impactAnalysisService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "stage", "STAGE_0_SKELETON"
        );
    }

    @PostMapping("/analyze")
    public ImpactReportResponse analyze(@Valid @RequestBody AnalyzeRequest request) {
        return impactAnalysisService.analyze(request);
    }
}
