package com.changeimpact.api;

import com.changeimpact.ai.AiAnalysisException;
import com.changeimpact.api.dto.AnalyzeRequest;
import com.changeimpact.api.dto.ImpactReportResponse;
import com.changeimpact.service.ImpactAnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnalysisController.class)
class AnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ImpactAnalysisService impactAnalysisService;

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.stage").value("STAGE_0_SKELETON"));
    }

    @Test
    void analyzeReturnsStructuredReport() throws Exception {
        ImpactReportResponse report = new ImpactReportResponse(
                "SINGLE_FILE_HEURISTIC",
                "InventoryService.java",
                ImpactReportResponse.RiskLevel.HIGH,
                "Signature changed from boolean to void and throws on insufficient stock.",
                List.of(new ImpactReportResponse.AffectedComponent(
                        "InventoryService.reserveInventory",
                        "MODIFIED",
                        "HIGH",
                        "Return type changed and exception behavior introduced",
                        List.of("line 15: public void reserveInventory(String sku, int quantity)")
                )),
                List.of(new ImpactReportResponse.PotentialRegression(
                        "Callers checking boolean return value will fail to compile",
                        ImpactReportResponse.RiskLevel.HIGH
                )),
                List.of("InventoryServiceTest"),
                List.of("Cross-file callers were not analyzed in Stage 0")
        );

        when(impactAnalysisService.analyze(any(AnalyzeRequest.class))).thenReturn(report);

        mockMvc.perform(post("/api/v1/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceLabel": "InventoryService.java",
                                  "diff": "- public boolean reserveInventory()\\n+ public void reserveInventory()"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.analysisMode").value("SINGLE_FILE_HEURISTIC"))
                .andExpect(jsonPath("$.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.unknowns[0]").value("Cross-file callers were not analyzed in Stage 0"));
    }

    @Test
    void analyzeRejectsEmptyInput() throws Exception {
        mockMvc.perform(post("/api/v1/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceLabel": "Empty"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void analyzeReturnsBadGatewayOnAiFailure() throws Exception {
        when(impactAnalysisService.analyze(any(AnalyzeRequest.class)))
                .thenThrow(new AiAnalysisException("GEMINI_API_KEY is not configured."));

        mockMvc.perform(post("/api/v1/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceCode": "class OrderService {}"
                                }
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("Bad Gateway"));
    }
}
