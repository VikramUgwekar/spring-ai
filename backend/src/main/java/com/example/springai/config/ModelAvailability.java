package com.example.springai.config;

import com.example.springai.web.ModelNotConfiguredException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ModelAvailability {

    private final String apiKey;
    private final String baseUrl;

    ModelAvailability(@Value("${spring.ai.openai.api-key:}") String apiKey,
                      @Value("${spring.ai.openai.base-url:https://api.openai.com}") String baseUrl) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }

    public boolean isConfigured() {
        return StringUtils.hasText(apiKey) || !baseUrl.contains("api.openai.com");
    }

    public void requireConfigured() {
        if (!isConfigured()) {
            throw new ModelNotConfiguredException();
        }
    }

    public String baseUrl() {
        return baseUrl;
    }
}
