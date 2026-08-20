package com.example.springai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.ai.openai.api-key=test-key",
        "app.rag.load-samples=false"
})
class UseCaseApiTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    void exposesTheUseCaseCatalog() throws Exception {
        mockMvc.perform(get("/api/use-cases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("chat"))
                .andExpect(jsonPath("$[?(@.id == 'rag-query')].endpoint").value("POST /api/rag/query"));
    }

    @Test
    void reportsConfiguredProvider() throws Exception {
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured").value(true));
    }
}
