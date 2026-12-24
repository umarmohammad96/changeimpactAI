package com.changeimpact.service;

import com.changeimpact.ai.AiAnalysisClient;
import com.changeimpact.api.dto.AnalyzeRequest;
import com.changeimpact.api.dto.ImpactReportResponse;
import org.springframework.stereotype.Service;

@Service
public class ImpactAnalysisService {

    private final FileReaderService fileReaderService;
    private final AiAnalysisClient aiAnalysisClient;

    public ImpactAnalysisService(FileReaderService fileReaderService, AiAnalysisClient aiAnalysisClient) {
        this.fileReaderService = fileReaderService;
        this.aiAnalysisClient = aiAnalysisClient;
    }

    public ImpactReportResponse analyze(AnalyzeRequest request) {
        // TODO: Orchestrate fileReaderService -> aiAnalysisClient.
        throw new UnsupportedOperationException("TODO: implement ImpactAnalysisService.analyze");
    }
}
