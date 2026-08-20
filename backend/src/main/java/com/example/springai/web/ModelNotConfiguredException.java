package com.example.springai.web;

public class ModelNotConfiguredException extends RuntimeException {

    public ModelNotConfiguredException() {
        super("No API key configured. Set OPENAI_API_KEY (or point OPENAI_BASE_URL at an "
                + "OpenAI-compatible server such as Ollama) and restart the application.");
    }
}
