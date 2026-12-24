package com.changeimpact.api;

import com.changeimpact.service.ImpactAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AnalysisController.class)
class AnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ImpactAnalysisService impactAnalysisService;

    // TODO: Write MockMvc tests for POST /api/v1/analyze and error cases.
}
