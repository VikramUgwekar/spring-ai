package com.example.springai.config;

import com.example.springai.web.ModelNotConfiguredException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ModelAvailability {

    private final String aiProvider;
    private final String embeddingProvider;
    private final String openaiApiKey;
    private final String openaiBaseUrl;
    private final String anthropicApiKey;
    private final String googleGenaiApiKey;
    private final String googleGenaiProjectId;

    ModelAvailability(@Value("${spring.ai.model.chat:openai}") String aiProvider,
                      @Value("${spring.ai.model.embedding.text:openai}") String embeddingProvider,
                      @Value("${spring.ai.openai.api-key:}") String openaiApiKey,
                      @Value("${spring.ai.openai.base-url:https://api.openai.com}") String openaiBaseUrl,
                      @Value("${spring.ai.anthropic.api-key:}") String anthropicApiKey,
                      @Value("${spring.ai.google.genai.api-key:}") String googleGenaiApiKey,
                      @Value("${spring.ai.google.genai.project-id:}") String googleGenaiProjectId) {
        this.aiProvider = aiProvider;
        this.embeddingProvider = embeddingProvider;
        this.openaiApiKey = openaiApiKey;
        this.openaiBaseUrl = openaiBaseUrl;
        this.anthropicApiKey = anthropicApiKey;
        this.googleGenaiApiKey = googleGenaiApiKey;
        this.googleGenaiProjectId = googleGenaiProjectId;
    }

    public boolean isConfigured() {
        boolean chatConfigured = switch (aiProvider.toLowerCase()) {
            case "openai" -> StringUtils.hasText(openaiApiKey) || !openaiBaseUrl.contains("api.openai.com");
            case "anthropic" -> StringUtils.hasText(anthropicApiKey);
            case "google-genai" -> StringUtils.hasText(googleGenaiApiKey);
            default -> false;
        };

        boolean embeddingConfigured = switch (embeddingProvider.toLowerCase()) {
            case "openai" -> StringUtils.hasText(openaiApiKey) || !openaiBaseUrl.contains("api.openai.com");
            case "google-genai" -> StringUtils.hasText(googleGenaiApiKey) && StringUtils.hasText(googleGenaiProjectId);
            default -> false;
        };

        return chatConfigured && embeddingConfigured;
    }

    public boolean isEmbeddingConfigured() {
        return switch (embeddingProvider.toLowerCase()) {
            case "openai" -> StringUtils.hasText(openaiApiKey) || !openaiBaseUrl.contains("api.openai.com");
            case "google-genai" -> StringUtils.hasText(googleGenaiApiKey) && StringUtils.hasText(googleGenaiProjectId);
            default -> false;
        };
    }

    public void requireConfigured() {
        if (!isConfigured()) {
            throw new ModelNotConfiguredException();
        }
    }

    public String getProvider() {
        return aiProvider;
    }

    public String baseUrl() {
        return openaiBaseUrl;
    }
}
